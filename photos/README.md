# Mosque Photos Storage (`photos/`)

This folder stores approved mosque WebP photos uploaded by `MosqueFinder` moderators/admins via the GitHub Contents API (`PUT /repos/appsabswer/MosqueFinder/contents/photos/<mosqueId>.webp`).

- Format: WebP (`≤ 150 KB`)
- Naming convention: `<mosqueId>.webp`
- Public delivery: Served automatically in-app via `https://cdn.jsdelivr.net/gh/appsabswer/MosqueFinder@<commitSha>/photos/<mosqueId>.webp` (with automatic fallback to `raw.githubusercontent.com` and optional GitLab mirror URL stored in Firestore `mosques/{mosqueId}`).
