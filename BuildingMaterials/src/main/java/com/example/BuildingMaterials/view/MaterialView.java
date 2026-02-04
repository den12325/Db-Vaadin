package com.example.BuildingMaterials.view;

import com.example.BuildingMaterials.entity.Category;
import com.example.BuildingMaterials.entity.Material;
import com.example.BuildingMaterials.entity.Supplier;
import com.example.BuildingMaterials.service.CategoryService;
import com.example.BuildingMaterials.service.MaterialService;
import com.example.BuildingMaterials.service.SupplierService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;

@Route(value = "materials", layout = MainLayout.class)
@PageTitle("Материалы")
public class MaterialView extends VerticalLayout {

    /* ================= DEPENDENCIES ================= */

    private final MaterialService materialService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;

    /* ================= UI ================= */

    private final Grid<Material> grid = new Grid<>();
    private ListDataProvider<Material> dataProvider;

    private final TextField searchField = new TextField("Поиск");
    private final ComboBox<SearchColumn> searchColumn =
            new ComboBox<>("Искать в");

    private final Button deleteSelected;

    private final Button clearFilters =
            new Button("Очистить фильтры", new Icon(VaadinIcon.CLOSE_CIRCLE));

    /* ================= CONSTRUCTOR ================= */

    public MaterialView(MaterialService materialService,
                        CategoryService categoryService,
                        SupplierService supplierService) {
        H1 title = new H1("🧱 Материалы");
        add(title);

        this.materialService = materialService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;

        configureGrid();
        configureSearch();
        configureClearButton();

        Button add = new Button("Добавить",
                e -> openEditDialog(new Material()));

        deleteSelected = new Button("Удалить выбранное", e ->
                grid.getSelectedItems().stream()
                        .findFirst()
                        .ifPresent(this::openDeleteDialog)
        );
        deleteSelected.getThemeNames().add("error");
        deleteSelected.setEnabled(false);

        add(
                new HorizontalLayout(searchColumn, searchField),
                new HorizontalLayout(add, deleteSelected, clearFilters),
                grid
        );

        setSizeFull();
    }

    /* ================= SEARCH ================= */

    private enum SearchColumn {
        ALL("Все"),
        ID("Id"),
        NAME("Название"),
        PRICE("Цена"),
        CATEGORY("Категория"),
        SUPPLIER("Поставщик");

        private final String label;

        SearchColumn(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private void configureSearch() {
        searchField.setPlaceholder("Введите текст...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.EAGER);

        searchColumn.setItems(SearchColumn.values());
        searchColumn.setValue(SearchColumn.ALL);
        searchColumn.setWidth("180px");

        searchField.addValueChangeListener(e -> applyFilter());
        searchColumn.addValueChangeListener(e -> applyFilter());
    }

    private void applyFilter() {
        String text = searchField.getValue();

        if (text == null || text.isBlank()) {
            dataProvider.clearFilters();
            return;
        }

        String value = text.toLowerCase();

        dataProvider.setFilter(material -> switch (searchColumn.getValue()) {
            case ALL -> contains(material.getId(), value)
                    || contains(material.getName(), value)
                    || contains(material.getPrice(), value)
                    || contains(
                    material.getCategory() != null
                            ? material.getCategory().getName()
                            : null,
                    value
            )
                    || contains(
                    material.getSupplier() != null
                            ? material.getSupplier().getName()
                            : null,
                    value
            );
            case ID -> contains(material.getId(), value);
            case NAME -> contains(material.getName(), value);
            case PRICE -> contains(material.getPrice(), value);
            case CATEGORY -> contains(
                    material.getCategory() != null
                            ? material.getCategory().getName()
                            : null,
                    value
            );
            case SUPPLIER -> contains(
                    material.getSupplier() != null
                            ? material.getSupplier().getName()
                            : null,
                    value
            );
        });
    }

    private boolean contains(Object field, String value) {
        return field != null &&
                field.toString().toLowerCase().contains(value);
    }

    private void configureClearButton() {
        clearFilters.addClickListener(e -> clearFilters());
        clearFilters.getElement().setAttribute("title", "Сбросить фильтры");
    }

    private void clearFilters() {
        searchField.clear();                 // очищаем текст
        searchColumn.setValue(SearchColumn.ALL); // сбрасываем колонку
        dataProvider.clearFilters();          // убираем фильтры
        grid.deselectAll();                   // опционально
    }

    /* ================= GRID ================= */

    private void configureGrid() {
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);

        dataProvider = new ListDataProvider<>(materialService.findAll());
        grid.setDataProvider(dataProvider);

        grid.addColumn(Material::getId)
                .setHeader("Id")
                .setAutoWidth(true)
                .setSortable(true);

        grid.addColumn(Material::getName)
                .setHeader("Название")
                .setSortable(true);

        grid.addColumn(Material::getPrice)
                .setHeader("Цена")
                .setSortable(true);

        grid.addColumn(Material::getQuantity)
                .setHeader("Количество")
                .setSortable(true);

        grid.addColumn(material ->
                        material.getCategory() != null
                                ? material.getCategory().getName()
                                : "Не указан"
                ).setHeader("Категория")
                .setSortable(true);

        grid.addColumn(m ->
                        m.getSupplier() != null
                                ? m.getSupplier().getName()
                                : "Не указан")
                .setHeader("Поставщик")
                .setSortable(true);

        grid.addComponentColumn(material -> {
            Button edit = new Button(new Icon(VaadinIcon.EDIT));
            edit.getElement().setAttribute("title", "Редактировать");
            edit.addClickListener(e -> openEditDialog(material));
            return edit;
        }).setHeader("Редактировать").setAutoWidth(true);

        grid.addSelectionListener(e ->
                deleteSelected.setEnabled(
                        !e.getAllSelectedItems().isEmpty()
                )
        );
    }

    /* ================= CREATE / EDIT ================= */

    private void openEditDialog(Material material) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Материал");

        TextField name = new TextField("Название");
        name.setWidthFull();
        name.setRequired(true);
        name.setMinLength(3);
        name.setErrorMessage("Минимум 3 символа");

        NumberField price = new NumberField("Цена");
        price.setWidthFull();
        price.setMin(0);
        price.setErrorMessage("Цена не может быть отрицательной");

        NumberField quantity = new NumberField("Количество");
        quantity.setWidthFull();
        quantity.setMin(0);
        quantity.setErrorMessage("Количество не может быть отрицательным");

        ComboBox<Category> categoryBox = new ComboBox<>("Категория");
        categoryBox.setWidthFull();
        categoryBox.setItems(categoryService.findAll());
        categoryBox.setItemLabelGenerator(Category::getName);

        ComboBox<Supplier> supplierBox = new ComboBox<>("Поставщик");
        supplierBox.setWidthFull();
        supplierBox.setItems(supplierService.findAll());
        supplierBox.setItemLabelGenerator(Supplier::getName);

        if (material.getName() != null) name.setValue(material.getName());
        if (material.getPrice() != null)
            price.setValue(material.getPrice().doubleValue());
        if (material.getQuantity() != null)
            quantity.setValue(material.getQuantity().doubleValue());
        if (material.getCategory() != null)
            categoryBox.setValue(material.getCategory());
        if (material.getSupplier() != null)
            supplierBox.setValue(material.getSupplier());

        Button save = new Button("Сохранить");
        Button cancel = new Button("Отмена", e -> dialog.close());
        save.setEnabled(false);

        Runnable validate = () -> {
            boolean valid =
                    !name.isEmpty()
                            && name.getValue().trim().length() >= 3
                            && (price.getValue() == null || price.getValue() >= 0)
                            && (quantity.getValue() == null || quantity.getValue() >= 0);
            save.setEnabled(valid);
        };

        name.addValueChangeListener(e -> validate.run());
        price.addValueChangeListener(e -> validate.run());
        quantity.addValueChangeListener(e -> validate.run());
        validate.run();

        save.addClickListener(e -> {

            boolean valid = true;

            if (name.isEmpty() || name.getValue().trim().length() < 3) {
                name.setInvalid(true);
                valid = false;
            } else name.setInvalid(false);

            if (price.getValue() != null && price.getValue() < 0) {
                price.setInvalid(true);
                valid = false;
            } else price.setInvalid(false);

            if (quantity.getValue() != null && quantity.getValue() < 0) {
                quantity.setInvalid(true);
                valid = false;
            } else quantity.setInvalid(false);

            if (!valid) return;

            material.setName(name.getValue().trim());
            material.setPrice(
                    price.getValue() != null
                            ? BigDecimal.valueOf(price.getValue())
                            : null
            );
            material.setQuantity(
                    quantity.getValue() != null
                            ? quantity.getValue().intValue()
                            : null
            );
            material.setCategory(categoryBox.getValue());
            material.setSupplier(supplierBox.getValue());

            materialService.save(material);
            refresh();
            dialog.close();
        });
        /* ---------- LAYOUT ---------- */
        dialog.setWidth("450px");
        // Кнопки рядом
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setSpacing(true);

        // Основной вертикальный контейнер: поля сверху, кнопки снизу
        VerticalLayout mainLayout = new VerticalLayout(name, price, quantity, categoryBox, supplierBox, buttonsLayout);
        mainLayout.setSpacing(true);
        mainLayout.setPadding(true);

        dialog.add(mainLayout);
        dialog.open();
    }

    /* ================= DELETE ================= */

    private void openDeleteDialog(Material material) {
        int affected = materialService.countAffectedRecords(material.getId());

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Удаление материала");
        dialog.setText(
                "Связанные записи сохранятся,\n" +
                        "внешний ключ будет установлен в NULL.\n\n" +
                        "Затронуто записей: " + affected
        );

        dialog.setConfirmText("Удалить");
        dialog.setConfirmButtonTheme("error primary");
        dialog.setCancelable(true);

        dialog.addConfirmListener(e -> {
            materialService.delete(material);
            refresh();
            grid.deselectAll();
            deleteSelected.setEnabled(false);
        });

        dialog.open();
    }

    /* ================= REFRESH ================= */

    private void refresh() {
        dataProvider.getItems().clear();
        dataProvider.getItems().addAll(materialService.findAll());
        dataProvider.refreshAll();
        applyFilter();
    }
}
