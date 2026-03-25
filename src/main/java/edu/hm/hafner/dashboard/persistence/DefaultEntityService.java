package edu.hm.hafner.dashboard.persistence;

import static java.util.stream.Collectors.toSet;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.util.SuppressMutation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service to interact with a database to store and load {@link Issue} and {@link Report} objects.
 *
 * @author Michael Schmid
 */
@Service
@Transactional
class DefaultEntityService implements EntityService {
    private final IssueRepository issueRepository;
    private final ReportRepository reportRepository;
    private final Mapper mapper;

    @PersistenceContext
    private final EntityManager manager;

    /**
     * Creates a new instance of {@link DefaultEntityService}.
     *
     * @param issueRepository
     *         JPA repository to store and load {@link Issue} objects
     * @param reportRepository
     *         JPA repository to store and load {@link Report} objects
     * @param mapper
     *         object relational mapper to convert dto to entity, and vice versa
     * @param manager
     *         entity manager to use to build custom queries
     */
    DefaultEntityService(
            @Autowired final IssueRepository issueRepository,
            @Autowired final ReportRepository reportRepository,
            @Autowired final Mapper mapper,
            @Autowired final EntityManager manager) {
        this.issueRepository = issueRepository;
        this.reportRepository = reportRepository;
        this.mapper = mapper;
        this.manager = manager;
    }

    @Override
    public Issue insert(final Issue issue) {
        IssueEntity entity = mapper.map(issue);

        IssueEntity saved = issueRepository.save(entity);

        return mapper.map(saved);
    }

    @Override
    public Report insert(final Report report) {
        ReportEntity entity = mapper.map(report);

        ReportEntity saved = reportRepository.save(entity);

        return mapper.map(saved);
    }

    @Override
    public Set<Issue> selectAllIssues() {
        return issueRepository.findAll().stream().map(mapper::map).collect(toSet());
    }

    @Override
    public Optional<Issue> selectIssue(final int id) {
        return issueRepository.findById(id).map(mapper::map);
    }

    @Override
    public Set<Report> selectAllReports() {
        return reportRepository.findAll().stream().map(mapper::map).collect(toSet());
    }

    @Override
    public Optional<Report> selectReport(final int id) {
        return reportRepository.findById(id).map(mapper::map);
    }

    @Override
    public Optional<Report> selectReportByToolIdAndOriginReportFile(
            final String toolId, final String originReportFile) {
        return reportRepository
                .findByToolIdAndOriginReportFile(toolId, originReportFile)
                .map(mapper::map);
    }

    @Override
    @SuppressMutation(justification = "not testable in unit test without using implementation details")
    public Set<String> findAllReferences() {
        TypedQuery<String> query =
                manager.createQuery("SELECT r.originReportFile FROM ReportEntity AS r", String.class);
        return new HashSet<>(query.getResultList());
    }

    @Override
    public void deleteAllReports() {
        reportRepository.deleteAll();
    }

    @Override
    public void deleteAllIssues() {
        issueRepository.deleteAll();
    }
}
