package edu.hm.hafner.dashboard.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * JPA repository to access {@link IssueEntity issue entities}.
 *
 * @author Michael Schmid
 */
interface IssueRepository extends JpaRepository<IssueEntity, Integer> {}
