package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePageResponse;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.exception.DuplicateTutorProfileEmailException;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.model.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TutorProfileService {
    private final TutorProfileRepository profiles;

    public TutorProfileService(TutorProfileRepository profiles) { this.profiles = profiles; }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, null);
        TutorProfile profile = new TutorProfile(
                trim(request.name()), email, trim(request.bio()), normalizeTags(request.tags()));
        try {
            return toResponse(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateTutorProfileEmailException(email);
        }
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse findAll(int page, int size) {
        return toPage(profiles.findAll(pageRequest(page, size)));
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) { return toResponse(getProfile(id)); }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getProfile(id);
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, id);
        profile.replace(trim(request.name()), email, trim(request.bio()), normalizeTags(request.tags()));
        try {
            return toResponse(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateTutorProfileEmailException(email);
        }
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getProfile(id);
        String name = request.isNameSupplied() ? trim(request.getName()) : profile.getName();
        String email = request.isEmailSupplied() ? normalizeEmail(request.getEmail()) : profile.getEmail();
        String bio = request.isBioSupplied() ? trim(request.getBio()) : profile.getBio();
        List<String> tags = request.isTagsSupplied() ? normalizeTags(request.getTags()) : profile.getTags();
        ensureEmailAvailable(email, id);
        profile.replace(name, email, bio, tags);
        try {
            return toResponse(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateTutorProfileEmailException(email);
        }
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse searchByTag(String tag, int page, int size) {
        return toPage(profiles.findDistinctByTag(requireTag(tag), pageRequest(page, size)));
    }

    private TutorProfile getProfile(Long id) {
        return profiles.findById(id).orElseThrow(() -> new TutorProfileNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long ignoredId) {
        profiles.findByEmailIgnoreCase(email).filter(existing -> !existing.getId().equals(ignoredId))
                .ifPresent(existing -> { throw new DuplicateTutorProfileEmailException(email); });
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0) throw new InvalidRequestException("Page must be at least 0.");
        if (size < 1 || size > 100) throw new InvalidRequestException("Size must be between 1 and 100.");
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private String requireTag(String tag) {
        if (tag == null || tag.trim().isEmpty() || tag.trim().length() > 40) {
            throw new InvalidRequestException("Tag must contain 1 to 40 nonblank characters after trimming.");
        }
        return tag.trim();
    }

    private TutorProfilePageResponse toPage(Page<TutorProfile> page) {
        return new TutorProfilePageResponse(page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                page.getTotalElements() == 0 || page.isFirst(), page.getTotalElements() == 0 || page.isLast());
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(profile.getId(), profile.getName(), profile.getEmail(), profile.getBio(),
                List.copyOf(profile.getTags()));
    }

    private String normalizeEmail(String email) { return trim(email).toLowerCase(Locale.ROOT); }
    private String trim(String value) { return value.trim(); }
    private List<String> normalizeTags(List<String> tags) { return tags.stream().map(String::trim).toList(); }
}
