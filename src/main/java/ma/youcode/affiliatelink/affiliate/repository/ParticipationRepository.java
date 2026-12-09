package ma.youcode.affiliatelink.affiliate.repository;

import ma.youcode.affiliatelink.affiliate.entity.Participation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    boolean existsByPublisherIdAndCampaignId(Long publisherId, Long campaignId);

    List<Participation> findAllByPublisherId(Long publisherId);

    Optional<Participation> findByIdAndPublisherId(Long id, Long publisherId);

    Optional<Participation> findByLinkCodeAndActiveTrue(String linkCode);

    Optional<Participation> findByLinkCode(String linkCode);
}
