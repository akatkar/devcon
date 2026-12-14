package com.katkar.devcon.conference;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface ConferenceRepository extends ListCrudRepository<Conference, Long> {
    Optional<Conference> findFirstByOrderByStartsOnDesc();
}
