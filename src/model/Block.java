package vectorquantization.model;

/**
 * Represents a block (vector) extracted from an image.
 * Each block is a 2D array of pixel values.
 */
public class Block {
    private final double[][] data;
    private final int blockSize;
    
    /**
     * Constructs a new block with the given data.
     * 
     * @param data The pixel data for this block
     */
    public Block(double[][] data) {
        this.data = data;
        this.blockSize = data.length;
    }
    
    /**
     * Creates a new empty block of the specified size.
     * 
     * @param blockSize The size of the block (blockSize × blockSize)
     * @return A new block filled with zeros
     */
    public static Block createEmpty(int blockSize) {
        return new Block(new double[blockSize][blockSize]);
    }
    
    /**
     * Gets the block data.
     * 
     * @return The 2D array of pixel values
     */
    public double[][] getData() {
        return data;
    }
    
    /**
     * Gets the block size.
     * 
     * @return The size of the block
     */
    public int getBlockSize() {
        return blockSize;
    }
    
    /**
     * Calculates the Euclidean distance between this block and another.
     * 
     * @param other The other block to compare with
     * @return The Euclidean distance
     */
    public double distanceTo(Block other) {
        if (this.blockSize != other.blockSize) {
            throw new IllegalArgumentException("Blocks must be of the same size");
        }
        
        double sum = 0.0;
        for (int i = 0; i < blockSize; i++) {
            for (int j = 0; j < blockSize; j++) {
                double diff = this.data[i][j] - other.data[i][j];
                sum += diff * diff;
            }
        }
        
        return Math.sqrt(sum);
    }
    
    /**
     * Creates a deep copy of this block.
     * 
     * @return A new Block instance with the same data
     */
    public Block copy() {
        double[][] newData = new double[blockSize][blockSize];
        for (int i = 0; i < blockSize; i++) {
            System.arraycopy(data[i], 0, newData[i], 0, blockSize);
        }
        return new Block(newData);
    }
}