# Rename-to-Sequence Design

**Date:** 2026-04-21
**Project:** `rename-to-sequence` (JavaFX 25)

## Purpose

Drag multiple files onto the app window and have them renamed in-place to a
sorted, sequentially-numbered format sharing a single short UUID prefix.

## Filename format

```
{uuid8}_{seq}.{ext}
```

- `uuid8` — first 8 hex chars of `UUID.randomUUID().toString()` (one value
  shared across the batch, so all files from a single drop are visually grouped).
- `seq` — zero-padded running number. Width is 3 by default, auto-widens when
  the batch has ≥ 1000 files.
- `ext` — original extension (substring after the last `.`). Files without an
  extension are renamed without one (no trailing dot).

Example: dropping `photo.jpg`, `shot.jpg`, `bg.png` could yield
`a3f2b8c1_001.jpg`, `a3f2b8c1_002.jpg`, `a3f2b8c1_003.png`.

## Ordering

Files are sorted by original filename using `String.CASE_INSENSITIVE_ORDER`
before numbering. The sequence starts at `001`.

## Multi-directory drops

Files keep their original parent directory. The UUID prefix and sequence number
are allocated globally across the batch (a single sort, a single counter),
even if files come from different folders.

## UI

FXML layout:
- Top: large `Label` acting as the drop target ("ここにファイルをドロップ").
- Bottom: `ListView<String>` showing per-file results, one line per file:
  - Success: `old-name → new-name`
  - Failure: `old-name ✗ reason` (e.g. collision, I/O error)

The drop target accepts `TransferMode.COPY`; the controller handles
`onDragOver` and `onDragDropped`.

## Rename logic

For each file in the sorted batch:

1. Resolve the target path in the file's parent directory.
2. Call `Files.move(src, dst)` with no `REPLACE_EXISTING` option.
3. On `FileAlreadyExistsException` or any `IOException`, record failure and
   continue with the rest of the batch.

Directories in the drop are silently skipped.

## Non-goals

- No undo.
- No rename preview before committing.
- No configurable format — UUID-underscore-sequence is hardcoded.
- No recursion into dropped directories.

## Files changed

- `src/main/resources/com/example/main.fxml` — add drop target + result list.
- `src/main/java/com/example/MainController.java` — drag/drop handlers +
  rename logic.
- `src/main/resources/com/example/style.css` — optional styling for drop area.
