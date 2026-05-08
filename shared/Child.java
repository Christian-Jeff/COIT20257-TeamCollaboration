package shared;

import java.io.Serializable;
/**
 * Child class represents a child member in a young family.
 * It stores basic child information such as gender and age.
 * This class implements Serializable so that Child objects
 * can be sent through streams and saved in binary files.
 */
public class Child implements Serializable {
    
    // Stores the gender of the child
    private String gender;
    
    // Store the age of the child
    private int age;
    
    // Default constructor
    // Creates an emty Child object.
    public Child() {
        
    }
     /**
     * Parameterised constructor.
     * Creates a Child object with gender and age values.
     * 
     * @param gender the gender of the child
     * @param age the age of the child
     */
    public Child(String gender, int age) {
        this.gender = gender;
        this.age = age;
        
    }
    
     /**
     * Returns the gender of the child.
     * 
     * @return the child's gender
     */
    public String getGender() {
        return gender;
    }
    
    /**
     * Sets the gender of the child.
     * 
     * @param gender the gender to set
     */
    public void setGender(String gender) {
        this.gender = gender;
        
    }
    
    /**
     * Returns the age of the child.
     * 
     * @return the child's age
     */
    public int getAge() {
        return age;
    }
    
    /**
     * Sets the age of the child.
     * 
     * @param age the age to set
     */
    public void setAge(int age) {
        this.age = age;
        
    }
    
    /**
     * Returns child details as a string.
     * 
     * @return formatted child information
     */
    @Override
    public String toString() {
        return "Gender: " + gender + ", Age: " + age;
    }
    
}
