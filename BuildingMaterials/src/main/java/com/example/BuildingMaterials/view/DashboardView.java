package com.example.BuildingMaterials.view;

import com.example.BuildingMaterials.entity.*;
import com.example.BuildingMaterials.service.*;
import com.vaadin.flow.component.board.Board;
import com.vaadin.flow.component.board.Row;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.*;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Статистика | Строительные материалы")
public class DashboardView extends VerticalLayout {

    private final MaterialService materialService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final WarehouseService warehouseService;
    private final SupplyService supplyService;

    @Autowired
    public DashboardView(MaterialService materialService,
                         CategoryService categoryService,
                         SupplierService supplierService,
                         WarehouseService warehouseService,
                         SupplyService supplyService) {

        this.materialService = materialService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
        this.warehouseService = warehouseService;
        this.supplyService = supplyService;

        buildUI();
    }

    private void buildUI() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 title = new H1("📊 Панель статистики");
        add(title);

        Board board = new Board();
        board.setSizeFull();

        // ===== 1 ROW: статистические карточки =====
        Row statsRow = new Row();
        statsRow.add(
                statCard("Материалы", materialService.findAll().size()),
                statCard("Категории", categoryService.findAll().size()),
                statCard("Поставщики", supplierService.findAll().size()),
                statCard("Склады", warehouseService.findAll().size())
        );

        // ===== 2 ROW: графики =====
        Row chartsRow = new Row();
        chartsRow.add(createMaterialsByQuantityChart(), 2);
        chartsRow.add(createSuppliesByMonthChart(), 2);

        board.add(statsRow, chartsRow);
        add(board);
    }

    // ===== карточка =====
    private Div statCard(String title, int value) {
        Div card = new Div();
        card.getStyle()
                .set("padding", "1.5rem")
                .set("background", "white")
                .set("border-radius", "8px")
                .set("box-shadow", "0 4px 10px rgba(0,0,0,0.1)")
                .set("text-align", "center");

        H3 h3 = new H3(String.valueOf(value));
        h3.getStyle().set("margin", "0");

        Span span = new Span(title);
        span.getStyle().set("color", "#666");

        card.add(h3, span);
        return card;
    }

    // ===== PIE: материалы по количеству =====
    private Chart createMaterialsByQuantityChart() {
        Chart chart = new Chart(ChartType.PIE);
        Configuration conf = chart.getConfiguration();
        conf.setTitle("Материалы по количеству");

        Tooltip tooltip = new Tooltip();
        tooltip.setPointFormat("<b>{point.y}</b> ед. ({point.percentage:.1f}%)");
        conf.setTooltip(tooltip);

        DataSeries series = new DataSeries("Количество");

        List<Material> materials = materialService.findAll();

        if (materials.isEmpty()) {
            series.add(new DataSeriesItem("Нет данных", 1));
        } else {
            for (Material material : materials) {
                int qty = material.getQuantity() != null ? material.getQuantity() : 0;
                series.add(new DataSeriesItem(material.getName(), qty));
            }
        }

        conf.addSeries(series);
        return chart;
    }

    // ===== COLUMN: поставки по месяцам =====
    private Chart createSuppliesByMonthChart() {
        Chart chart = new Chart(ChartType.COLUMN);
        Configuration conf = chart.getConfiguration();
        conf.setTitle("Поставки по месяцам (по годам)");

        List<Supply> supplies = supplyService.findAll();

        String[] monthNames = {
                "Январь", "Февраль", "Март", "Апрель",
                "Май", "Июнь", "Июль", "Август",
                "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        };

        // XAxis — месяцы
        XAxis xAxis = new XAxis();
        xAxis.setCategories(monthNames);
        conf.addxAxis(xAxis);

        // YAxis — количество поставок
        YAxis yAxis = new YAxis();
        yAxis.setTitle("Количество поставок");
        conf.addyAxis(yAxis);

        /*
         * Группировка:
         * Год -> Месяц -> Количество
         */
        Map<Integer, Map<Integer, Long>> groupedData =
                supplies.stream()
                        .filter(s -> s.getSupplyDate() != null)
                        .collect(Collectors.groupingBy(
                                s -> s.getSupplyDate().getYear(),
                                Collectors.groupingBy(
                                        s -> s.getSupplyDate().getMonthValue(),
                                        Collectors.counting()
                                )
                        ));

        // Для каждого года — своя серия
        for (Map.Entry<Integer, Map<Integer, Long>> yearEntry : groupedData.entrySet()) {
            Integer year = yearEntry.getKey();
            Map<Integer, Long> monthMap = yearEntry.getValue();

            DataSeries series = new DataSeries("Год " + year);

            for (int month = 1; month <= 12; month++) {
                long count = monthMap.getOrDefault(month, 0L);
                series.add(new DataSeriesItem(monthNames[month - 1], count));
            }

            conf.addSeries(series);
        }

        // Tooltip — аккуратный и понятный
        Tooltip tooltip = new Tooltip();
        tooltip.setPointFormat("<b>{point.y}</b> поставок");
        conf.setTooltip(tooltip);

        return chart;
    }
}
