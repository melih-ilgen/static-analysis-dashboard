/**
 * User interface layer of the analysis dashboard. Provides all services that render the different pages of the analysis
 * dashboard. Note that the actual UI is rendered in the browser, so these services simply select the corresponding
 * template pages with an associated model instance that will be transferred to the browser.
 *
 * <p>
 * Some of the UI pages use AJAX to update the content dynamically: these calls are all handled by the
 * {@link edu.hm.hafner.dashboard.web.IssuesDetailController} service.
 * </p>
 */
@DefaultAnnotation(NonNull.class)
package edu.hm.hafner.dashboard.web;

import edu.umd.cs.findbugs.annotations.DefaultAnnotation;
import edu.umd.cs.findbugs.annotations.NonNull;
