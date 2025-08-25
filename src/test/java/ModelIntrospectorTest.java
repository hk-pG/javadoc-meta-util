import org.example.Customer;
import org.junit.jupiter.api.Test;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class ModelIntrospectorTest {

    @Test
    public void exportFieldsAndAccessors() throws Exception {
        Class<?> clazz = Customer.class;

        try (PrintWriter pw = new PrintWriter(new FileWriter(clazz.getSimpleName() + ".tsv"))) {
            // ヘッダ行
            pw.println(joinWithTab("ClassName", "FieldName", "Type", "Accessor", "JapaneseName"));

            for (Field f : clazz.getDeclaredFields()) {
                String fieldName = f.getName();
                String type = f.getType().getSimpleName();

                // getter/setter 検出
                List<String> accessors = new ArrayList<>();
                String getterName = "get" + capitalize(fieldName);
                String setterName = "set" + capitalize(fieldName);

                for (Method m : clazz.getDeclaredMethods()) {
                    if (m.getName().equals(getterName)) accessors.add("getter");
                    if (m.getName().equals(setterName)) accessors.add("setter");
                }

                // 可変長のリストで管理
                List<String> row = new ArrayList<>();
                row.add(clazz.getSimpleName());   // ClassName
                row.add(fieldName);              // FieldName
                row.add(type);                   // Type
                row.add(String.join(",", accessors)); // Accessor
                row.add("");                     // JapaneseName（空欄）

                pw.println(joinWithTab(row));
            }
        }
    }

    private String joinWithTab(String... values) {
        return String.join("\t", values);
    }

    private String joinWithTab(List<String> values) {
        return String.join("\t", values);
    }

    private String capitalize(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
