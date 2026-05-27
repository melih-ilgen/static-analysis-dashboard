package edu.hm.hafner.dashboard.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * JPA repository to access {@link IssueEntity issue entities}.
 *
 * @author Michael Schmid
 */
interface IssueRepository extends JpaRepository<IssueEntity, Integer> {
    /**
     * Returns all issues of a report that match the specified category.
     *
     * @param origin
     * the origin of the report
     * @param reference
     * the reference of the report
     * @param category
     * the category to filter by
     * @return the filtered issues
     */
    List<IssueEntity> findAllByOriginAndReferenceAndCategory(String origin, String reference, String category);

    /**
     * Returns all issues of a report that match the specified severity.
     *
     * @param origin
     * the origin of the report
     * @param reference
     * the reference of the report
     * @param severity
     * the severity to filter by
     * @return the filtered issues
     */
    List<IssueEntity> findAllByOriginAndReferenceAndSeverity(String origin, String reference, String severity);

    /**
     * Returns all issues of a report that match the specified type.
     *
     * @param origin
     * the origin of the report
     * @param reference
     * the reference of the report
     * @param type
     * the type to filter by
     * @return the filtered issues
     */
    List<IssueEntity> findAllByOriginAndReferenceAndType(String origin, String reference, String type);

    /**
     * Returns all issues of a report without a specific property filter.
     *
     * @param origin the origin of the report
     * @param reference the reference of the report
     * @return the issues
     */
    List<IssueEntity> findAllByOriginAndReference(String origin, String reference);

    /**
     * Returns all issues of a report that match the specified file name.
     *
     * @param origin
     * the origin of the report
     * @param reference
     * the reference of the report
     * @param fileName
     * the file name to filter by
     * @return the filtered issues
     */
    List<IssueEntity> findAllByOriginAndReferenceAndFileName(String origin, String reference, String fileName);
}
