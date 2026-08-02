package com.woolf.voice.campaign.repository;

import com.woolf.voice.campaign.domain.Lead;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Provides MongoDB persistence and campaign-scoped lead queries. */
public interface LeadRepository extends MongoRepository<Lead, String> {

  /** Returns all leads for analytics and campaign-level operational views. */
  List<Lead> findByCampaignId(String campaignId);
}
