"use client";

import { Suspense, use } from "react";

import {ChatView} from "@/components/chat/chat-view";
import { RequireAuth } from "@/components/providers/require-auth";

function ChatContent({
  params,
}: {
  params: Promise<{ repoid: string }>;
}) {
  const { repoid } = use(params);

  return <ChatView repoId={repoid} />;
}

export default function ChatPage({
  params,
}: {
  params: Promise<{ repoid: string }>;
}) {
  return (
    <RequireAuth>
      <Suspense fallback={<div>Loading chat...</div>}>
        <ChatContent params={params} />
      </Suspense>
    </RequireAuth>
  );
}