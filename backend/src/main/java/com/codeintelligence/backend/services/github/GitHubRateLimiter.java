package com.codeintelligence.backend.services.github;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Component 
public class GitHubRateLimiter {

    private final long delayMs;

    public GitHubRateLimiter(@Value("${app.github.api-delay-ms:50}") long delayMs ){
        this.delayMs = delayMs;
    }

    public void pause(){
        if(delayMs <= 0){
            return;
        }

        try{
            Thread.sleep(delayMs);
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();

            throw new IllegalStateException("Interrupted while rate limiting", e);
        }
    }
    
}

/*
GitHub Rate Limiter:

Suppose we have a GitHub repository containing 10,000 files. During repository indexing, we need to fetch the content of these files using GitHub API requests. If we send too many requests continuously, we may hit GitHub's API rate limits, causing requests to be rejected or temporarily blocked.

To handle this, we use a GitHub Rate Limiter. It introduces a small delay of 50 milliseconds between file-fetching requests. This allows us to fetch files gradually instead of sending too many requests at once.

Once all the required files are fetched, the process stops.

In short: It helps us control the frequency of GitHub API requests and reduces the risk of hitting rate limits during repository indexing.
*/
