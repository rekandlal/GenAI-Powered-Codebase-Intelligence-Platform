
import Link from "next/link";
import {
  ArrowRight,
  FolderGit2,
  MessageSquareCode,
  Sparkles,
  BrainCircuit,
} from "lucide-react";

import { BrandMark } from "@/components/layout/app-shell";
import { ModeToggle } from "@/components/ui/mode-toggle";
import { buttonVariants } from "@/components/ui/button";

import { cn } from "@/lib/utils";
import { getGithubLoginUrl } from "@/lib/api";

export default function HomePage() {
  return (
    <div className="relative min-h-svh overflow-hidden">
      <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(ellipse_at_top,oklch(from_var(--primary)_l_c_h/0.12),transparent_55%)]" />

      <header className="relative z-10 mx-auto flex h-14 w-full max-w-5xl items-center justify-between px-4">
        <BrandMark />

        <div className="flex items-center gap-2">
          <ModeToggle />

          <Link
            href="/login"
            className={cn(buttonVariants({ variant: "ghost", size: "sm" }))}
          >
            Sign in
          </Link>
        </div>
      </header>

      <main className="relative z-10 mx-auto flex w-full max-w-5xl flex-col gap-16 px-4 py-16 md:py-24">
        {/* Hero Section */}
        <section className="mx-auto max-w-3xl space-y-6 text-center">
          <div className="mx-auto flex size-16 items-center justify-center rounded-2xl bg-primary/10 text-primary shadow-sm">
            <BrainCircuit className="size-9" />
          </div>

          <div className="space-y-3">
            <p className="text-sm font-medium tracking-wider text-primary uppercase">
              AI-Powered Codebase Intelligence
            </p>

            <h1 className="font-heading text-4xl font-semibold tracking-tight sm:text-6xl">
              GenAI Codebase Agent
            </h1>

            <p className="mx-auto max-w-2xl text-lg text-muted-foreground text-balance">
              Understand your codebase without reading every file.
              Connect your GitHub repositories and let AI explore,
              understand, and answer questions about your code.
            </p>
          </div>

          <div className="flex flex-wrap items-center justify-center gap-3">
            <a
              href={getGithubLoginUrl()}
              className={cn(
                buttonVariants({ size: "lg" }),
                "inline-flex items-center gap-1.5"
              )}
            >
              <FolderGit2 className="size-4" />
              Connect GitHub
              <ArrowRight className="size-4" />
            </a>

            <Link
              href="/login"
              className={cn(
                buttonVariants({ variant: "outline", size: "lg" })
              )}
            >
              Explore the Platform
            </Link>
          </div>
        </section>

        {/* Features Section */}
        <section className="grid gap-4 md:grid-cols-3">
          {[
            {
              title: "Connect Your Repository",
              body: "Securely connect GitHub and access your public and private repositories.",
              icon: FolderGit2,
            },
            {
              title: "AI-Powered Code Understanding",
              body: "Index source files, generate embeddings, and retrieve relevant code using RAG.",
              icon: Sparkles,
            },
            {
              title: "Chat With Your Codebase",
              body: "Ask questions about your project and get context-aware answers with source citations.",
              icon: MessageSquareCode,
            },
          ].map((item) => (
            <div
              key={item.title}
              className="rounded-2xl border bg-card/80 p-5 shadow-xs backdrop-blur"
            >
              <div className="mb-4 flex size-10 items-center justify-center rounded-xl bg-muted">
                <item.icon className="size-5 text-foreground" />
              </div>

              <h2 className="font-medium">{item.title}</h2>

              <p className="mt-1.5 text-sm text-muted-foreground">
                {item.body}
              </p>
            </div>
          ))}
        </section>

        {/* Bottom Section */}
        <section className="mx-auto max-w-2xl space-y-3 text-center">
          <h2 className="font-heading text-2xl font-semibold tracking-tight">
            Your Codebase. One AI Agent.
          </h2>

          <p className="text-sm text-muted-foreground">
            Spend less time searching through files and more time building.
            Let your AI codebase agent help you understand your project.
          </p>
        </section>
      </main>
    </div>
  );
}
