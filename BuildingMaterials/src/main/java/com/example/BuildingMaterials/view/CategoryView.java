package com.example.BuildingMaterials.view;

import com.example.BuildingMaterials.entity.Category;
import com.example.BuildingMaterials.service.CategoryService;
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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/* =========================================================
 *                    VIEW: CATEGORY
 * ========================================================= */

@Route(value = "categories", layout = MainLayout.class)
@PageTitle("Категории")
public class CategoryView extends VerticalLayout {

    /* =========================================================
     *                    DEPENDENCIES
     * ========================================================= */

    private final CategoryService service;

    /* =========================================================
     *                    UI COMPONENTS
     * ========================================================= */

    private final Grid<Category> grid = new Grid<>();
    private ListDataProvider<Category> dataProvider;

    private final TextField searchField = new TextField("Поиск");
    private final ComboBox<SearchColumn> searchColumn =
            new ComboBox<>("Искать в");

    private final Button delete;

    private final Button clearFilters =
            new Button("Очистить фильтры", new Icon(VaadinIcon.CLOSE_CIRCLE));

    /* =========================================================
     *                    CONSTRUCTOR
     * ========================================================= */

    public CategoryView(CategoryService service) {
        H1 title = new H1("📦 Категории материалов");
        add(title);

        this.service = service;

        configureGrid();
        configureSearch();
        configureClearButton();

        Button add = new Button("Добавить", e -> openDialog(new Category()));

        delete = new Button("Удалить выбранное", e ->
                grid.getSelectedItems().stream()
                        .findFirst()
                        .ifPresent(this::openDeleteDialog)
        );
        delete.getThemeNames().add("error");
        delete.setEnabled(false);

        add(
                new HorizontalLayout(searchColumn, searchField),
                new HorizontalLayout(add, delete, clearFilters),
                grid
        );

        setSizeFull();
    }

    /* =========================================================
     *                    SEARCH
     * ========================================================= */

    private enum SearchColumn {
        ALL("Все"),
        ID("Id"),
        NAME("Название"),
        DESCRIPTION("Описание");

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

        dataProvider.setFilter(category -> switch (searchColumn.getValue()) {
            case ALL -> contains(category.getId(), value)
                    || contains(category.getName(), value)
                    || contains(category.getDescription(), value);
            case ID -> contains(category.getId(), value);
            case NAME -> contains(category.getName(), value);
            case DESCRIPTION -> contains(category.getDescription(), value);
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

    /* =========================================================
     *                    GRID
     * ========================================================= */

    private void configureGrid() {
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);

        dataProvider = new ListDataProvider<>(service.findAll());
        grid.setDataProvider(dataProvider);

        grid.addColumn(Category::getId)
                .setHeader("Id")
                .setAutoWidth(true)
                .setSortable(true);

        grid.addColumn(Category::getName)
                .setHeader("Название")
                .setAutoWidth(true)
                .setSortable(true);

        grid.addColumn(Category::getDescription)
                .setHeader("Описание")
                .setAutoWidth(true)
                .setSortable(true);

        grid.addComponentColumn(category -> {
            Button edit = new Button(new Icon(VaadinIcon.EDIT));
            edit.addClickListener(e -> openDialog(category));
            return edit;
        }).setHeader("Редактировать");

        grid.addSelectionListener(event ->
                delete.setEnabled(!event.getAllSelectedItems().isEmpty())
        );
    }

    /* =========================================================
     *                    CREATE / EDIT DIALOG
     * ========================================================= */

    private void openDialog(Category category) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Категория");

        /* ---------- FIELDS ---------- */
        TextField name = new TextField("Название");
        name.setWidthFull();
        name.setRequired(true);
        name.setMinLength(3);
        name.setErrorMessage("Название обязательно (минимум 3 символа)");

        TextField description = new TextField("Описание");
        description.setWidthFull();
        description.setMaxLength(255);
        description.setHelperText("Не более 255 символов");

        if (category.getName() != null) {
            name.setValue(category.getName());
        }
        if (category.getDescription() != null) {
            description.setValue(category.getDescription());
        }

        /* ---------- BUTTONS ---------- */
        Button save = new Button("Сохранить");
        Button cancel = new Button("Отмена", e -> dialog.close());

        save.setEnabled(false);

        /* ---------- LIVE VALIDATION ---------- */
        name.addValueChangeListener(e ->
                save.setEnabled(!name.isEmpty()
                        && name.getValue().trim().length() >= 3)
        );

        /* ---------- SAVE LOGIC ---------- */
        save.addClickListener(e -> {
            boolean valid = true;

            if (name.isEmpty() || name.getValue().trim().length() < 3) {
                name.setInvalid(true);
                valid = false;
            } else {
                name.setInvalid(false);
            }

            if (!valid) {
                return;
            }

            category.setName(name.getValue().trim());
            category.setDescription(
                    description.isEmpty()
                            ? null
                            : description.getValue().trim()
            );

            service.save(category);
            refresh();
            dialog.close();
        });

        /* ---------- LAYOUT ---------- */
        dialog.setWidth("450px");
        // Кнопки рядом
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setSpacing(true);

        // Основной вертикальный контейнер: поля сверху, кнопки снизу
        VerticalLayout mainLayout = new VerticalLayout(name, description, buttonsLayout);
        mainLayout.setSpacing(true);
        mainLayout.setPadding(true);

        dialog.add(mainLayout);
        dialog.open();
    }

    /* =========================================================
     *                    DELETE DIALOG
     * ========================================================= */

    private void openDeleteDialog(Category category) {
        int affected = service.countAffectedRecords(category.getId());

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Удаление категории");
        dialog.setText(
                "Связанные материалы сохранятся,\n" +
                        "но поле категории будет установлено в NULL.\n\n" +
                        "Затронет записей: " + affected
        );

        dialog.setConfirmText("Удалить");
        dialog.setConfirmButtonTheme("error primary");
        dialog.setCancelable(true);

        dialog.addConfirmListener(e -> {
            service.deleteCategoryAndDetachMaterials(category.getId());
            refresh();
            grid.deselectAll();
            delete.setEnabled(false);
        });

        dialog.open();
    }

    /* =========================================================
     *                    REFRESH DATA
     * ========================================================= */

    private void refresh() {
        dataProvider.getItems().clear();
        dataProvider.getItems().addAll(service.findAll());
        dataProvider.refreshAll();
    }
}
