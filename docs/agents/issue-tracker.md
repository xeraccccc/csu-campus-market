# GitHub Issues

Issues and specs for this repo live in `xeraccccc/csu-campus-market`.
Use the GitHub connector when it supports the requested action. Otherwise, use
`gh` when it is installed and authenticated.

Before publishing anything, verify that the target is `xeraccccc/csu-campus-market`.
Check the repository metadata in the connector or run `gh repo view --json nameWithOwner`.
Pass the verified repository explicitly to the connector or use
`--repo xeraccccc/csu-campus-market` with `gh`.

- Publish a ticket with the connector's issue creation action or `gh issue create --title "..." --body-file <path>`.
- Fetch a ticket with the connector's issue lookup or `gh issue view <number> --json number,title,body,labels,comments`.
- List tickets with the connector or `gh issue list`, using the appropriate state and label filters.
- Link child tickets with GitHub sub-issues. If unavailable, put `Part of #<parent>` in the child body.
- Record blockers with GitHub issue dependencies. If unavailable, put `Blocked by: #<number>` in the ticket body. A ticket is unblocked when all blockers are closed.
- Manage labels, post updates, and close resolved tickets through the connector or with `gh issue edit`, `gh issue comment`, and `gh issue close`. Post the resolution before closing.

**PRs as a request surface: no.**
