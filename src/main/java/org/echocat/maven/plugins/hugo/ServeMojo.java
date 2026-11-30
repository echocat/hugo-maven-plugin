package org.echocat.maven.plugins.hugo;

import static org.echocat.maven.plugins.hugo.model.Config.configOf;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.echocat.maven.plugins.hugo.model.Config;
import org.echocat.maven.plugins.hugo.utils.FailureException;

/** Runs the Hugo preview server in the foreground. */
@Mojo(name = "serve", requiresProject = false)
public class ServeMojo extends BaseMojo {

    @Parameter(property = "hugo.config")
    private File config;

    @Parameter(property = "hugo.port", defaultValue = "1313")
    private int port;

    @Parameter(property = "hugo.bind", defaultValue = "127.0.0.1")
    private String bind;

    @Parameter(property = "hugo.buildDrafts", defaultValue = "false")
    private boolean buildDrafts;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        try {
            final List<String> args = new ArrayList<>();
            args.add("server");
            args.add("--port");
            args.add(Integer.toString(port));
            args.add("--bind");
            args.add(bind);
            if (buildDrafts) {
                args.add("--buildDrafts");
            }
            if (config != null) {
                final Config resolved = configOf(config.toPath().toAbsolutePath());
                args.add(resolved.parameterName());
                args.add(resolved.path().toString());
            }
            hugo().execute(arguments(args), workingDirectory());
        } catch (FailureException e) {
            throw new MojoFailureException(e.getMessage(), e);
        } catch (RuntimeException e) {
            throw new MojoExecutionException(e.getMessage(), e);
        }
    }
}
