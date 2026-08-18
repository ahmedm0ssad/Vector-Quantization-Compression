# Vector Quantization Image Compression System

Lossy image compression using **LBG + K-means** vector quantization, implemented in **Java** with configurable block sizes.

## Overview

- **LBG (Linde-Buzo-Gray) + K-means** — iterative codebook training for vector quantization.
- **Configurable block sizes** — tune the quantization granularity for different quality/size trade-offs.
- **Evaluation** — MSE and compression ratio reported for each image.

## Structure

```
├── src/
│   ├── VectorQuantizationApp.java      # Main application
│   ├── compression/
│   │   ├── Codebook.java
│   │   ├── LBGAlgorithm.java
│   │   └── VectorQuantizer.java
│   ├── model/
│   │   ├── Block.java
│   │   └── CompressionResult.java
│   └── utils/
│       └── ImageProcessor.java
└── README.md
```

## Libraries Used

- `java.awt`, `javax.imageio` — image I/O and manipulation
- `java.io` — file handling

## Build & Run

```bash
javac src/**/*.java
```

Requires a Java JDK.