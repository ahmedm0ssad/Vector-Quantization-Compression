package vectorquantization.model;

import vectorquantization.compression.Codebook;

/**
 * Contains the results of the vector quantization compression process.
 */
public class CompressionResult {
    private final int[] blockIndices;
    private final Codebook codebook;
    private final double[][] reconstructedImage;
    private final double mse;
    private final double compressionRatio;
    
    /**
     * Constructs a new CompressionResult with the specified components.
     * 
     * @param blockIndices The indices of code vectors for each block
     * @param codebook The codebook used for compression
     * @param reconstructedImage The reconstructed image
     * @param mse The Mean Squared Error between original and reconstructed image
     * @param compressionRatio The achieved compression ratio
     */
    public CompressionResult(int[] blockIndices, Codebook codebook, 
                           double[][] reconstructedImage, double mse, 
                           double compressionRatio) {
        this.blockIndices = blockIndices;
        this.codebook = codebook;
        this.reconstructedImage = reconstructedImage;
        this.mse = mse;
        this.compressionRatio = compressionRatio;
    }
    
    /**
     * Gets the indices of code vectors for each block.
     * 
     * @return The block indices
     */
    public int[] getBlockIndices() {
        return blockIndices;
    }
    
    /**
     * Gets the codebook used for compression.
     * 
     * @return The codebook
     */
    public Codebook getCodebook() {
        return codebook;
    }
    
    /**
     * Gets the reconstructed image.
     * 
     * @return The reconstructed image
     */
    public double[][] getReconstructedImage() {
        return reconstructedImage;
    }
    
    /**
     * Gets the Mean Squared Error between original and reconstructed image.
     * 
     * @return The MSE value
     */
    public double getMse() {
        return mse;
    }
    
    /**
     * Gets the achieved compression ratio.
     * 
     * @return The compression ratio
     */
    public double getCompressionRatio() {
        return compressionRatio;
    }
    
    /**
     * Gets a summary of the compression metrics.
     * 
     * @return A string containing the compression metrics
     */
    public String getMetricsSummary() {
        return String.format(
            "Vector Quantization Compression Metrics:\n" +
            "- Mean Squared Error: %.4f\n" +
            "- Compression Ratio: %.2f:1\n" +
            "- Codebook Size: %d code vectors\n" +
            "- Total Blocks: %d",
            mse, compressionRatio, codebook.size(), blockIndices.length
        );
    }
}