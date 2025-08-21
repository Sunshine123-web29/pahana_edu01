package controller;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class TableToCsv {
    public static String toCsv(TableView<?> table) {
        StringBuilder sb = new StringBuilder();

        // headers
        for (int i = 0; i < table.getColumns().size(); i++) {
            TableColumn<?, ?> c = table.getColumns().get(i);
            sb.append(escape(c.getText()));
            if (i < table.getColumns().size() - 1) sb.append(',');
        }
        sb.append('\n');

        // rows
        for (Object row : table.getItems()) {
            for (int i = 0; i < table.getColumns().size(); i++) {
                TableColumn col = table.getColumns().get(i);
                Object val = col.getCellObservableValue(row) == null ? null
                        : col.getCellObservableValue(row).getValue();
                sb.append(escape(val));
                if (i < table.getColumns().size() - 1) sb.append(',');
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private static String escape(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v);
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
}
