package net.aneantis.mojo.author;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import net.aneantis.mojo.author.xmldata.XMLFileInfo;
import net.aneantis.mojo.author.xmldata.XMLJavaMethod;
import org.apache.maven.model.Developer;
import org.apache.maven.plugin.logging.Log;

/**
 *
 * @author juherr
 */
public final class AuthorXmlWriter {

    private final String encoding;
    private final Log logger;

    public AuthorXmlWriter(final String encoding, final Log logger) {
        this.encoding = encoding;
        this.logger = logger;
    }

    public void write(final AuthorXmlWriterContext context) throws AuthorPluginException {
        Writer w = null;
        try {
            w = Files.newBufferedWriter(context.getDestinationFile().toPath(), StandardCharsets.UTF_8);
            
            w.write("<?xml version=\"1.0\" encoding=\"" + encoding + "\"?>\n");
            w.write("<author sourceNumber=\"" + context.getSourceFileNumber() + "\">\n");
            
            for (Map.Entry<Developer, List<String>> developer : context.getAuthorsFiles().entrySet()) {
                String name = developer.getKey().getName() != null ? escapeXml(developer.getKey().getName()) : "Unknown name";
                String email = developer.getKey().getEmail() != null ? escapeXml(developer.getKey().getEmail()) : "Unknown email";
                String id = developer.getKey().getId() != null ? escapeXml(developer.getKey().getId()) : "";
                
                w.write("  <developer id=\"" + id + "\" name=\"" + name + "\" email=\"" + email + "\">\n");
                
                for (String file : developer.getValue()) {
                    w.write("    <class>" + escapeXml(file) + "</class>\n");
                }
                w.write("  </developer>\n");
            }
            w.write("</author>\n");
            
        } catch (IOException e) {
            throw new AuthorPluginException("Exception while writing file[" + context.getDestinationFile().getAbsolutePath() + "]", e);
        } finally {
            if (w != null) {
                try {
                    w.close();
                } catch (IOException ex) {
                    logger.warn(ex);
                }
            }
        }
    }

    public void write(final FileXmlWriterContext context) throws AuthorPluginException {
        Writer w = null;
        try {
            w = Files.newBufferedWriter(context.getDestinationFile().toPath(), StandardCharsets.UTF_8);
            
            w.write("<?xml version=\"1.0\" encoding=\"" + encoding + "\"?>\n");
            w.write("<author sourceNumber=\"" + context.getSourceFileNumber() + "\">\n");
            
            for (Map.Entry<String, XMLFileInfo> files : context.getAuthorsFiles().entrySet()) {
                w.write("  <class name=\"" + escapeXml(files.getKey()) + "\">\n");

                for (Developer dev : files.getValue().getMainDevelopers()) {
                    String name = dev.getName() != null ? escapeXml(dev.getName()) : "Unknown name";
                    String email = dev.getEmail() != null ? escapeXml(dev.getEmail()) : "Unknown email";
                    String id = dev.getId() != null ? escapeXml(dev.getId()) : "";
                    
                    w.write("    <developer id=\"" + id + "\" name=\"" + name + "\" email=\"" + email + "\"/>\n");
                }

                for (Entry<XMLJavaMethod, Set<Developer>> entry : files.getValue().getMethodDevelopers().entrySet()) {
                    String signature = escapeXml(entry.getKey().getSignature());
                    w.write("    <method signature=\"" + signature + "\" line=\"" + entry.getKey().getLineNumber() + "\" lineCount=\"" + entry.getKey().getLineCount() + "\">\n");
                    
                    for (Developer dev : entry.getValue()) {
                        String name = dev.getName() != null ? escapeXml(dev.getName()) : "Unknown name";
                        String email = dev.getEmail() != null ? escapeXml(dev.getEmail()) : "Unknown email";
                        String id = dev.getId() != null ? escapeXml(dev.getId()) : "";
                        
                        w.write("      <developer id=\"" + id + "\" name=\"" + name + "\" email=\"" + email + "\"/>\n");
                    }
                    w.write("    </method>\n");
                }
                w.write("  </class>\n");
            }
            w.write("</author>\n");
            
        } catch (IOException e) {
            throw new AuthorPluginException("Exception while writing file[" + context.getDestinationFile().getAbsolutePath() + "]", e);
        } finally {
            if (w != null) {
                try {
                    w.close();
                } catch (IOException ex) {
                    logger.warn(ex);
                }
            }
        }
    }
    
    private String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&apos;");
    }
}