package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPageResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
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
@RequestMapping("/api/listings")
@Validated
public class TutoringOfferController {
    private final TutoringOfferService offers;

    public TutoringOfferController(TutoringOfferService offers) { this.offers = offers; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutoringOfferResponse create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return offers.create(request);
    }

    @GetMapping
    public TutoringOfferPageResponse findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return offers.findAll(page, size);
    }

    @GetMapping("/{id}")
    public TutoringOfferResponse findById(@PathVariable @Positive Long id) { return offers.findById(id); }

    @PutMapping("/{id}")
    public TutoringOfferResponse replace(
            @PathVariable @Positive Long id, @Valid @RequestBody TutoringOfferReplaceRequest request) {
        return offers.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutoringOfferResponse patch(
            @PathVariable @Positive Long id, @Valid @RequestBody TutoringOfferPatchRequest request) {
        return offers.patch(id, request);
    }

    @GetMapping("/search")
    public TutoringOfferPageResponse searchByTag(
            @RequestParam @NotBlank @TrimmedSize(min = 1, max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return offers.searchByTag(tag, page, size);
    }

    @GetMapping("/by-owner/{ownerId}")
    public TutoringOfferPageResponse findByOwnerId(
            @PathVariable @Positive Long ownerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return offers.findByOwnerId(ownerId, page, size);
    }
}
