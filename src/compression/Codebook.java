package vectorquantization.compression;

import java.util.ArrayList;
import java.util.List;
import vectorquantization.model.Block;

/**
 * Represents a codebook of representative vectors for vector quantization.
 */
public class Codebook {
    private final List<Block> codeVectors;
    private final int blockSize;
    
    /**
     * Creates a new codebook with the specified block size.
     * 
     * @param blockSize The size of blocks in the codebook
     */
    public Codebook(int blockSize) {
        this.codeVectors = new ArrayList<>();
        this.blockSize = blockSize;
    }
    
    /**
     * Adds a code vector to the codebook.
     * 
     * @param codeVector The vector to add
     */
    public void addCodeVector(Block codeVector) {
        if (codeVector.getBlockSize() != blockSize) {
            throw new IllegalArgumentException("Code vector size must match codebook block size");
        }
        codeVectors.add(codeVector);
    }
    
    /**
     * Gets the size of the codebook (number of code vectors).
     * 
     * @return The codebook size
     */
    public int size() {
        return codeVectors.size();
    }
    
    /**
     * Gets a code vector by its index.
     * 
     * @param index The index of the code vector
     * @return The code vector
     */
    public Block getCodeVector(int index) {
        return codeVectors.get(index);
    }
    
    /**
     * Gets all code vectors in the codebook.
     * 
     * @return The list of code vectors
     */
    public List<Block> getAllCodeVectors() {
        return new ArrayList<>(codeVectors);
    }
    
    /**
     * Finds the index of the closest code vector to the given block.
     * 
     * @param block The block to find the closest match for
     * @return The index of the closest code vector
     */
    public int findClosestCodeVectorIndex(Block block) {
        if (codeVectors.isEmpty()) {
            throw new IllegalStateException("Codebook is empty");
        }
        
        double minDistance = Double.MAX_VALUE;
        int closestIndex = -1;
        
        for (int i = 0; i < codeVectors.size(); i++) {
            double distance = block.distanceTo(codeVectors.get(i));
            if (distance < minDistance) {
                minDistance = distance;
                closestIndex = i;
            }
        }
        
        return closestIndex;
    }
    
    /**
     * Finds the closest code vector to the given block.
     * 
     * @param block The block to find the closest match for
     * @return The closest code vector
     */
    public Block findClosestCodeVector(Block block) {
        int index = findClosestCodeVectorIndex(block);
        return codeVectors.get(index);
    }
}