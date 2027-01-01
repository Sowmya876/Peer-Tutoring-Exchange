package edu.sst.peertutoringexchange.dto;

import java.util.List;

public record TutoringOfferResponse(
        Long id, String title, String topic, String learnerLevel, List<String> tags, Long ownerId) {
}
