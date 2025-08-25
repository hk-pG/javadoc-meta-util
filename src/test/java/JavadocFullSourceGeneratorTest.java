import org.junit.jupiter.api.Test;

import java.nio.file.*;
import java.util.*;

public class JavadocFullSourceGeneratorTest {

    /** フィールド情報 */
    static class FieldInfo {
        String fieldName;
        String type;
        String accessor;
        String japaneseName;
    }

    /** TSVを読み込んでFieldInfoリストに変換 */
    private List<FieldInfo> loadFields(Path input) throws Exception {
        List<String> lines = Files.readAllLines(input);
        List<FieldInfo> fields = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String[] cols = lines.get(i).split("\t");
            FieldInfo f = new FieldInfo();
            f.fieldName = cols[1];
            f.type = cols[2];
            f.accessor = cols[3];
            f.japaneseName = cols[4];
            fields.add(f);
        }
        return fields;
    }

    /** クラス全体を生成 */
    private String generateClass(String className, List<FieldInfo> fields) {

        return "public class " + className + " {\n\n" +
                generateFields(fields) +
                generateGetters(fields) +
                generateSetters(fields) +
                "}\n";
    }

    /** フィールド部分 */
    private String generateFields(List<FieldInfo> fields) {
        StringBuilder sb = new StringBuilder();
        for (FieldInfo f : fields) {
            sb.append("    /** ").append(f.japaneseName).append(" */\n");
            sb.append("    private ").append(f.type).append(" ").append(f.fieldName).append(";\n\n");
        }
        return sb.toString();
    }

    /** getter部分 */
    private String generateGetters(List<FieldInfo> fields) {
        StringBuilder sb = new StringBuilder();
        for (FieldInfo f : fields) {
            if (f.accessor.contains("getter")) {
                sb.append("    /**\n");
                sb.append("     * ").append(f.japaneseName).append("を取得する。\n");
                sb.append("     * @return ").append(f.japaneseName).append("\n");
                sb.append("     */\n");
                sb.append("    public ").append(f.type).append(" get")
                        .append(capitalize(f.fieldName)).append("() {\n");
                sb.append("        return ").append(f.fieldName).append(";\n");
                sb.append("    }\n\n");
            }
        }
        return sb.toString();
    }

    /** setter部分 */
    private String generateSetters(List<FieldInfo> fields) {
        StringBuilder sb = new StringBuilder();
        for (FieldInfo f : fields) {
            if (f.accessor.contains("setter")) {
                sb.append("    /**\n");
                sb.append("     * ").append(f.japaneseName).append("を設定する。\n");
                sb.append("     * @param ").append(f.fieldName).append(" ").append(f.japaneseName).append("\n");
                sb.append("     */\n");
                sb.append("    public void set").append(capitalize(f.fieldName))
                        .append("(").append(f.type).append(" ").append(f.fieldName).append(") {\n");
                sb.append("        this.").append(f.fieldName).append(" = ").append(f.fieldName).append(";\n");
                sb.append("    }\n\n");
            }
        }
        return sb.toString();
    }

    /** 先頭大文字化 */
    private String capitalize(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @Test
    public void testGenerate() throws Exception {
        Path input = Paths.get("Customer.tsv");
        List<FieldInfo> fields = loadFields(input);

        String className = "Customer"; // 1列目から取ってもOK
        String result = generateClass(className, fields);

        System.out.println(result);
    }
}
