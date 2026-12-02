package com.codeintelligence.backend.services.github;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.Base64;


import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class GithubApiClient {
    
    private static final String API_BASE = "https://api.github.com"; // In this endpoint have other information(url) to fetch current user gihub and repo information
    
    private final RestClient.Builder restClientBuilder;

    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_MAP = new ParameterizedTypeReference<>() {};

    private static final ParameterizedTypeReference<Map<String, Object>> MAP = new ParameterizedTypeReference<>() {};

    private RestClient client(String accessToken){
          return restClientBuilder
                .baseUrl(API_BASE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .defaultHeader(HttpHeaders.USER_AGENT, "Codebase-Intelligence")
                .build();
    }

    public List<Map<String, Object>> listUserRepos(String accessToken){

        List<Map<String, Object>> fetch_allRepo = new ArrayList<>();

        // using pagination technique used to fetch only chunck of repos at a time instead fetching all at once
        int page = 1;

        while(page <= 10){ // fetch 10 repo at once
            final int currentPage = page;

            List<Map<String, Object>> pageRepos = client(accessToken)
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/user/repos")
                            .queryParam("affiliation", "owner,collaborator,organization_member")
                            .queryParam("sort", "updated")
                            .queryParam("per_page", 100)
                            .queryParam("page", currentPage)
                            .build()).retrieve().body(LIST_MAP);

            if (pageRepos == null || pageRepos.isEmpty()) {
                break;
            }

            fetch_allRepo.addAll(pageRepos);
            if (pageRepos.size() < 100) {
                break;
            }
            page++;
        }

        return fetch_allRepo;
    }


    public Map<String, Object> getRepoTree(String accessToken, String owner, String repo, String branch) {
        return client(accessToken)
                .get()
                .uri("/repos/{owner}/{repo}/git/trees/{branch}?recursive=1", owner, repo, branch)
                .retrieve()
                .body(MAP);
    }

    public String getFileContent(String accessToken, String owner, String repo, String path) {
        Map<String, Object> body = client(accessToken)
                .get()
                .uri("/repos/{owner}/{repo}/contents/{path}", owner, repo, path)
                .retrieve()
                .body(MAP);
        if (body == null) {
            return null;
        }
        Object encoding = body.get("encoding");
        Object content = body.get("content");
        if (content == null) {
            return null;
        }
        if ("base64".equals(String.valueOf(encoding))) {
            String raw = String.valueOf(content).replaceAll("\\s", "");
            return new String(Base64.getDecoder().decode(raw), StandardCharsets.UTF_8);
        }
        return String.valueOf(content);
    }

}

// RestClient is used to send HTTP requests from our backend to another application or API and receive its response.

/*

For example:
restClient
    .get()
    .uri("/user/repos")
    .retrieve()
    .body(LIST_MAP);


This code:
1. Sends a GET request.
2. Specifies the API endpoint.
3. Receives the response.
4. Converts the response into our expected Java type.
So, RestClient simplifies HTTP communication between applications.

*/