package de.thm.skinsentry.lint;

import com.android.tools.lint.client.api.UElementHandler;
import com.android.tools.lint.detector.api.Category;
import com.android.tools.lint.detector.api.Detector;
import com.android.tools.lint.detector.api.Implementation;
import com.android.tools.lint.detector.api.Issue;
import com.android.tools.lint.detector.api.JavaContext;
import com.android.tools.lint.detector.api.Scope;
import com.android.tools.lint.detector.api.Severity;

import org.jetbrains.uast.UCallExpression;
import org.jetbrains.uast.UElement;

import java.util.Collections;
import java.util.List;

public class ComposeTextDetector extends Detector
        implements Detector.UastScanner {

    public static final Issue ISSUE = Issue.create(
            "ComposeHardcodedText",
            "Hardcoded text in Compose",
            "Use stringResource() for user-visible text.",
            Category.I18N,
            6,
            Severity.WARNING,
            new Implementation(
                    ComposeTextDetector.class,
                    Scope.JAVA_FILE_SCOPE
            )
    );

    @Override
    public List<Class<? extends UElement>> getApplicableUastTypes() {
        return Collections.singletonList(UCallExpression.class);
    }

    @Override
    public UElementHandler createUastHandler(JavaContext context) {
        return new UElementHandler() {

            @Override
            public void visitCallExpression(UCallExpression node) {
                if (!"Text".equals(node.getMethodName())) {
                    return;
                }

                if (node.getSourcePsi() == null) {
                    return;
                }

                String source = node.getSourcePsi().getText();

                boolean hardcoded = source.matches(
                        "(?s)^\\s*Text\\s*\\(\\s*(text\\s*=\\s*)?\".*"
                );

                if (hardcoded) {
                    context.report(
                            ISSUE,
                            node,
                            context.getLocation(node),
                            "Use stringResource() instead of hardcoded Compose text"
                    );
                }
            }
        };
    }
}