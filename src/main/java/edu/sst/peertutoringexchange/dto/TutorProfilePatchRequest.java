package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import edu.sst.peertutoringexchange.validation.TrimmedSize;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.List;

public class TutorProfilePatchRequest {
    private String name;
    private String email;
    private String bio;
    private List<String> tags;
    private boolean nameSupplied;
    private boolean emailSupplied;
    private boolean bioSupplied;
    private boolean tagsSupplied;

    @JsonSetter("name") public void setName(String value) { nameSupplied = true; name = value; }
    @JsonSetter("email") public void setEmail(String value) { emailSupplied = true; email = value; }
    @JsonSetter("bio") public void setBio(String value) { bioSupplied = true; bio = value; }
    @JsonSetter("tags") public void setTags(List<String> value) { tagsSupplied = true; tags = value; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getBio() { return bio; }
    public List<String> getTags() { return tags; }
    @JsonIgnore public boolean isNameSupplied() { return nameSupplied; }
    @JsonIgnore public boolean isEmailSupplied() { return emailSupplied; }
    @JsonIgnore public boolean isBioSupplied() { return bioSupplied; }
    @JsonIgnore public boolean isTagsSupplied() { return tagsSupplied; }

    @AssertTrue(message = "must be nonblank and 2 to 100 characters after trimming")
    public boolean isNameValid() { return !nameSupplied || name != null && !name.isBlank() && new TrimmedSizeValidatorAdapter(2, 100).valid(name); }
    @AssertTrue(message = "must be a valid email and at most 254 characters")
    public boolean isEmailValid() { return !emailSupplied || email != null && email.length() <= 254 && new EmailCheck().valid(email); }
    @AssertTrue(message = "must be nonblank and 5 to 1000 characters after trimming")
    public boolean isBioValid() { return !bioSupplied || bio != null && !bio.isBlank() && new TrimmedSizeValidatorAdapter(5, 1000).valid(bio); }
    @AssertTrue(message = "must contain at most 10 nonblank tags of 1 to 40 characters")
    public boolean isTagsValid() {
        return !tagsSupplied || tags != null && tags.size() <= 10
                && tags.stream().allMatch(tag -> tag != null && !tag.isBlank() && new TrimmedSizeValidatorAdapter(1, 40).valid(tag));
    }

    private static final class TrimmedSizeValidatorAdapter {
        private final int min; private final int max;
        private TrimmedSizeValidatorAdapter(int min, int max) { this.min = min; this.max = max; }
        private boolean valid(String value) { int length = value.trim().length(); return length >= min && length <= max; }
    }
    private static final class EmailCheck {
        private boolean valid(String value) { return value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"); }
    }
}
