/**
 * Usecase layer of the analysis dashboard. Provides an {@link edu.hm.hafner.dashboard.usecase.IssuesService} to parse
 * static analysis reports and save them into the database. Additionally, several services are available to query and
 * aggregate issues and reports.
 */
@DefaultAnnotation(NonNull.class)
package edu.hm.hafner.dashboard.usecase;

import edu.umd.cs.findbugs.annotations.DefaultAnnotation;
import edu.umd.cs.findbugs.annotations.NonNull;
