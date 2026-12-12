package com.katkar.devconf.speaker;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SpeakerRepository extends ListCrudRepository<Speaker, Long> {

    Optional<Speaker> findByGithubUsername(String githubUsername);

    List<Speaker> findByIdInOrderByNameAsc(Collection<Long> ids);

}
