# Mode B: Data Collection Pipeline

## Architecture

```
Android System Events
  ├── FileObserver (filesystem monitoring)
  ├── FIFO Honeyfiles (decoy triggers)
  ├── AccessibilityService (locker detection)
        ↓
Event Normalization Layer
        ↓
Byte Chunk Extractor (4KB samples)
        ↓
JNI Bridge → Native Detection Core
```

## Components

### 1. RansomFileObserver
- Monitors: `/sdcard/{Documents,Download,DCIM,Pictures}`
- Events: `CREATE`, `MODIFY`, `OPEN`, `MOVED_TO`, `MOVED_FROM`
- Non-blocking, interrupt-driven

### 2. HoneyfileManager
- Creates FIFO decoys: `financial_report.pdf`, `backup_2023.docx`, `salary_data.xlsx`
- High-confidence trigger on access
- Near-zero false positives

### 3. LockerAccessibilityService
- Detects rapid window focus hijacking (>5 in 500ms)
- Identifies screen-locking ransomware
- No file encryption required

### 4. EventNormalizer
- Converts raw events → `NormalizedEvent`
- Assigns confidence levels
- Triggers chunk extraction when needed

### 5. ChunkExtractor
- Extracts 4KB samples from modified files
- Throttled: 1 read per file per second
- Safe: catches all exceptions silently

### 6. NativeDetector (JNI)
- Handoff point to C++ detection core
- Receives: `pid`, `dataChunk`, `eventType`, `confidence`
- Returns: verdict (0=benign, 1=suspicious, 2=malicious)

## Usage

1. Grant storage permissions
2. Enable accessibility service in Settings
3. Tap **START** in app
4. Monitor real-time event stream

## Performance

- Idle CPU: ~0%
- Active CPU: <4%
- No polling loops
- Event-driven only

## Security

- No private app storage access
- No keystroke logging
- Minimal data retention
- User-space only (no root)

## Build

```bash
./gradlew assembleDebug
```

Native library builds automatically via CMake.

## Next Steps

Mode B produces normalized events. The unified detection core (Mode C) will implement:
- Shannon entropy calculation
- KL divergence analysis
- SPRT sequential testing
- Verdict generation
