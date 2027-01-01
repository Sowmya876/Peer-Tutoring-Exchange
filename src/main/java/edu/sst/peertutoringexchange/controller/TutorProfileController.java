package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePageResponse;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import edu.sst.peertutoringexchange.validation.TrimmedSize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
@Validated
public class TutorProfileController {
    private final TutorProfileService profiles;

    public TutorProfileController(TutorProfileService profiles) { this.profiles = profiles; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutorProfileResponse create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return profiles.create(request);
    }

    @GetMapping
    public TutorProfilePageResponse findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return profiles.findAll(page, size);
    }

    @GetMapping("/{id}")
    public TutorProfileResponse findById(@PathVariable @Positive Long id) { return profiles.findById(id); }

    @PutMapping("/{id}")
    public TutorProfileResponse replace(
            @PathVariable @Positive Long id, @Valid @RequestBody TutorProfileReplaceRequest request) {
        return profiles.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutorProfileResponse patch(
            @PathVariable @Positive Long id, @Valid @RequestBody TutorProfilePatchRequest request) {
        return profiles.patch(id, request);
    }

    @GetMapping("/search")
    public TutorProfilePageResponse searchByTag(
            @RequestParam @NotBlank @TrimmedSize(min = 1, max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return profiles.searchByTag(tag, page, size);
    }
}
