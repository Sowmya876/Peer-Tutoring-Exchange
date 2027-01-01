package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPageResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.exception.TutoringOfferNotFoundException;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.model.TutorProfile;
import edu.sst.peertutoringexchange.model.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TutoringOfferService {
    private final TutoringOfferRepository offers;
    private final TutorProfileRepository profiles;

    public TutoringOfferService(TutoringOfferRepository offers, TutorProfileRepository profiles) {
        this.offers = offers;
        this.profiles = profiles;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = getOwner(request.ownerId());
        TutoringOffer offer = new TutoringOffer(trim(request.title()), trim(request.topic()),
                trim(request.learnerLevel()), normalizeTags(request.tags()), owner);
        return toResponse(offers.save(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findAll(int page, int size) {
        return toPage(offers.findAll(pageRequest(page, size)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) { return toResponse(getOffer(id)); }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOffer(id);
        TutorProfile owner = getOwner(request.ownerId());
        offer.replace(trim(request.title()), trim(request.topic()), trim(request.learnerLevel()),
                normalizeTags(request.tags()), owner);
        return toResponse(offers.save(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOffer(id);
        TutorProfile owner = request.isOwnerIdSupplied() ? getOwner(request.getOwnerId()) : offer.getOwner();
        offer.replace(request.isTitleSupplied() ? trim(request.getTitle()) : offer.getTitle(),
                request.isTopicSupplied() ? trim(request.getTopic()) : offer.getTopic(),
                request.isLearnerLevelSupplied() ? trim(request.getLearnerLevel()) : offer.getLearnerLevel(),
                request.isTagsSupplied() ? normalizeTags(request.getTags()) : offer.getTags(), owner);
        return toResponse(offers.save(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse searchByTag(String tag, int page, int size) {
        return toPage(offers.findDistinctByTag(requireTag(tag), pageRequest(page, size)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findByOwnerId(Long ownerId, int page, int size) {
        if (!profiles.existsById(ownerId)) throw new TutorProfileNotFoundException(ownerId);
        return toPage(offers.findByOwner_Id(ownerId, pageRequest(page, size)));
    }

    private TutorProfile getOwner(Integer ownerId) {
        return profiles.findById(ownerId.longValue())
                .orElseThrow(() -> new TutorProfileNotFoundException(ownerId.longValue()));
    }

    private TutoringOffer getOffer(Long id) {
        return offers.findById(id).orElseThrow(() -> new TutoringOfferNotFoundException(id));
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

    private TutoringOfferPageResponse toPage(Page<TutoringOffer> page) {
        return new TutoringOfferPageResponse(page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                page.getTotalElements() == 0 || page.isFirst(), page.getTotalElements() == 0 || page.isLast());
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(offer.getId(), offer.getTitle(), offer.getTopic(), offer.getLearnerLevel(),
                List.copyOf(offer.getTags()), offer.getOwner().getId());
    }

    private String trim(String value) { return value.trim(); }
    private List<String> normalizeTags(List<String> tags) { return tags.stream().map(String::trim).toList(); }
}
