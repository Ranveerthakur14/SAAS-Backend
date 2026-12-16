package com.example.businessflow.business;





import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

    /** Sirf naye category banate waqt use hota hai, update mein code nahi badalta. */
    @Pattern(regexp = "^$|^[A-Za-z_]{2,30}$", message = "Code can have only letters and underscore (2 to 30)")
    private String code;

    @NotBlank(message = "Category name required")
    @Size(max = 60, message = "Name too long")
    private String name;

    private Boolean active;
}