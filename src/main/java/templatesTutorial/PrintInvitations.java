package templatesTutorial;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import java.beans.XMLDecoder;
import java.io.*;
import java.util.List;
import java.util.Properties;

public class PrintInvitations {
    public static void main(String[] args) {
        String xmlFilePath = "friends.xml";
        List<Person> persons = readPersonsFromXml(xmlFilePath);
        if (persons == null || persons.isEmpty()) {
            System.err.println("Failed to read friend data or data is empty; unable to generate invitations!");
            return;
        }

        // 生成基础版邀请函
        generateBasicInvitations(persons, "invitations_basic.txt");
        // 生成进阶版邀请函
        generateAdvancedInvitations(persons, "invitations_advanced.html");
    }

    /**
     * 生成基础版邀请函（纯文本格式）
     */
    private static void generateBasicInvitations(List<Person> persons, String outputPath) {
        Properties velocityProps = new Properties();
        velocityProps.setProperty("resource.loader", "class");
        velocityProps.setProperty("class.resource.loader.class",
                "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        Velocity.init(velocityProps);

        VelocityContext context = new VelocityContext();
        context.put("persons", persons);

        File outputFile = new File(outputPath);
        if (outputFile.getParentFile() != null && !outputFile.getParentFile().exists()) {
            outputFile.getParentFile().mkdirs();
        }

        try (
                InputStream templateStream = PrintInvitations.class.getClassLoader().getResourceAsStream("invitation_basic.vm");
                Reader templateReader = new InputStreamReader(templateStream, "UTF-8");
                Writer writer = new OutputStreamWriter(new FileOutputStream(outputFile), "UTF-8")
        ) {
            Velocity.evaluate(context, writer, "BasicInvitationTemplate", templateReader);
            System.out.println("Basic invitations generated: " + outputFile.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Failed to generate basic invitations:");
            e.printStackTrace();
        }
    }

    /**
     * 生成进阶版邀请函（HTML格式 + 性别称谓）
     */
    private static void generateAdvancedInvitations(List<Person> persons, String outputPath) {
        Properties velocityProps = new Properties();
        velocityProps.setProperty("resource.loader", "class");
        velocityProps.setProperty("class.resource.loader.class",
                "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        Velocity.init(velocityProps);

        VelocityContext context = new VelocityContext();
        context.put("persons", persons);
        context.put("genderEnum", Gender.class);

        File outputFile = new File(outputPath);
        if (outputFile.getParentFile() != null && !outputFile.getParentFile().exists()) {
            outputFile.getParentFile().mkdirs();
        }

        try (
                InputStream templateStream = PrintInvitations.class.getClassLoader().getResourceAsStream("invitation_advanced.vm");
                Reader templateReader = new InputStreamReader(templateStream, "UTF-8");
                Writer writer = new OutputStreamWriter(new FileOutputStream(outputFile), "UTF-8")
        ) {
            Velocity.evaluate(context, writer, "AdvancedInvitationTemplate", templateReader);
            System.out.println("Advanced invitations generated: " + outputFile.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Failed to generate advanced invitations:");
            e.printStackTrace();
        }
    }

    /**
     * 从XML文件读取Person列表
     */
    private static List<Person> readPersonsFromXml(String xmlPath) {
        File xmlFile = new File(xmlPath);
        if (!xmlFile.exists()) {
            System.err.println("Error: friends.xml file does not exist!");
            System.err.println("Please run the CreateSampleData class first. Expected path: " + xmlFile.getAbsolutePath());
            return null;
        }

        try (FileInputStream fis = new FileInputStream(xmlFile);
             XMLDecoder decoder = new XMLDecoder(fis)) {
            Object result = decoder.readObject();
            if (result instanceof List<?>) {
                return (List<Person>) result;
            } else {
                System.err.println("Invalid data format in friends.xml; cannot convert to List<Person>!");
                return null;
            }
        } catch (Exception e) {
            System.err.println("Failed to read friends.xml: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}