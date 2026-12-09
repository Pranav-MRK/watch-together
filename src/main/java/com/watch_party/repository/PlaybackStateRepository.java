package com.watch_party.repository;

import com.watch_party.entity.PlaybackState;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaybackStateRepository
        extends JpaRepository<PlaybackState, Long> {
}
