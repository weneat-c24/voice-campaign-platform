package com.woolf.voice.campaign.repository;

import com.woolf.voice.campaign.domain.Campaign;
import com.woolf.voice.campaign.domain.CampaignStatus;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Provides MongoDB persistence and status queries for campaign documents. */
public interface CampaignRepository extends MongoRepository<Campaign, String> {

  /** Finds campaigns by lifecycle state so schedulers can focus on active work. */
  List<Campaign> findByStatus(CampaignStatus status);
}
