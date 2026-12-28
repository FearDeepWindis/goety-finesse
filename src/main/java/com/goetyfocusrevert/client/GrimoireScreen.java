package com.goetyfocusrevert.client;

import com.goetyfocusrevert.grimoire.GrimoireEntry;
import com.goetyfocusrevert.grimoire.GrimoireKind;
import com.goetyfocusrevert.grimoire.GrimoireNames;
import com.goetyfocusrevert.grimoire.GrimoireServer;
import com.goetyfocusrevert.grimoire.GrimoireSnapshot;
import com.goetyfocusrevert.network.ModNetwork;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 三本 Goety 魔法书的自定义管理界面：左页为已记录列表，右页为可添加对象。
 * 背景裁剪自 Goety 的 assets/goety/textures/gui/black_book.png（Goety 以 MIT License 发布）。
 */
public class GrimoireScreen extends Screen {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("goety_finesse", "textures/gui/grimoire_book.png");
    private static final int BOOK_W = 256;
    private static final int BOOK_H = 180;
    private static final int ROWS = 8;
    private static final int ROW_H = 12;
    private static final int LEFT_CENTER = 70;
    private static final int RIGHT_CENTER = 195;
    private static final int LEFT_PAGE_X = 12;
    private static final int LEFT_PAGE_W = 116;
    private static final int TAB_Y = 20;
    private static final int TAB_W = LEFT_PAGE_W / 2;
    private static final int LEFT_LIST_Y = 38;
    private static final int LEFT_TEXT_X = 12;
    private static final int LEFT_TEXT_W = 88;
    private static final int LEFT_REMOVE_X = 96;
    private static final int RIGHT_TEXT_X = 144;
    private static final int RIGHT_TEXT_W = 84;
    private static final int RIGHT_ADD_X = 232;
    private static final int REFRESH_X = 228;
    private static final int REFRESH_W = 22;
    private static final int PAGING_Y = 145;
    private static final int PAGING_ARROW_OFFSET = 34;
    private static final int CLOSE_X = 8;
    private static final int CLOSE_Y = 5;
    private static final int CLOSE_W = 14;

    private final GrimoireKind kind;
    private final List<GrimoireEntry> allTypes = new ArrayList<>();
    private List<GrimoireEntry> types;
    private List<GrimoireEntry> entities;
    private List<GrimoireEntry> nearby;
    private EditBox searchBox;
    private int tab;
    private int leftPage;
    private int rightPage;
    private String search = "";
    private int bookX;
    private int bookY;

    public GrimoireScreen(GrimoireSnapshot snapshot) {
        super(Component.m_237115_(kindFor(snapshot).itemLangKey()));
        this.kind = kindFor(snapshot);
        this.tab = snapshot.sneaking ? 1 : 0;
        this.types = snapshot.types;
        this.entities = snapshot.entities;
        this.nearby = snapshot.nearby;
        buildAllTypes();
    }

    private static GrimoireKind kindFor(GrimoireSnapshot snapshot) {
        GrimoireKind kind = GrimoireKind.byId(snapshot.kindId);
        return kind == null ? GrimoireKind.GOODWILL : kind;
    }

    private void buildAllTypes() {
        this.allTypes.clear();
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES) {
            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (key == null) {
                continue;
            }
            if (this.kind == GrimoireKind.GRUDGE && GrimoireKind.isGrudgeExcludedType(type)) {
                continue;
            }
            // 只列出实际可记录的生物物种：过滤掉弹射物、标记、船等 MISC 技术实体，
            // 以及缺少本地化名称会显示成 entity.mod.id 的生僻注册项。
            if (type.m_20674_() == MobCategory.MISC || !GrimoireNames.hasTranslation(type, key)) {
                continue;
            }
            this.allTypes.add(new GrimoireEntry(key.toString(), GrimoireNames.typeName(type, key), key.toString()));
        }
        this.allTypes.sort(Comparator.comparing(entry -> entry.name.toLowerCase(Locale.ROOT)));
    }

    @Override
    protected void m_7856_() {
        this.bookX = (this.f_96543_ - BOOK_W) / 2;
        this.bookY = (this.f_96544_ - BOOK_H) / 2;
        this.searchBox = new EditBox(this.f_96547_, this.bookX + RIGHT_TEXT_X, this.bookY + 24, 100, 10,
                Component.m_237115_("gui.goety_finesse.grimoire.search"));
        this.searchBox.m_94199_(40);
        this.searchBox.m_94167_(Component.m_237115_("gui.goety_finesse.grimoire.search").getString());
        this.searchBox.m_94151_(value -> {
            this.search = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
            this.rightPage = 0;
        });
        this.searchBox.f_93623_ = this.tab == 1;
        this.searchBox.f_93624_ = this.tab == 1;
        this.m_142416_(this.searchBox);
    }

    public boolean matchesKind(int kindId) {
        return this.kind.id() == kindId;
    }

    public void applySnapshot(GrimoireSnapshot snapshot) {
        if (!matchesKind(snapshot.kindId)) {
            return;
        }
        this.types = snapshot.types;
        this.entities = snapshot.entities;
        this.nearby = snapshot.nearby;
        clampPages();
    }

    @Override
    public boolean m_7043_() {
        return false;
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.m_280273_(graphics);
        int bx = this.bookX;
        int by = this.bookY;
        Font font = this.f_96547_;
        graphics.m_280218_(TEXTURE, bx, by, 0, 0, BOOK_W, BOOK_H);

        drawText(graphics, Component.m_237115_(this.kind.itemLangKey()),
                bx + LEFT_CENTER - this.f_96547_.m_92852_(Component.m_237115_(this.kind.itemLangKey())) / 2,
                by + 8, 0x2A1A0E);
        drawCloseButton(graphics, mouseX, mouseY);
        drawTab(graphics, 0, mouseX, mouseY);
        drawTab(graphics, 1, mouseX, mouseY);
        drawRecordedList(graphics, mouseX, mouseY);
        drawRightPanel(graphics, mouseX, mouseY, font);
        super.m_88315_(graphics, mouseX, mouseY, partialTick);
    }

    private void drawCloseButton(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = this.bookX + CLOSE_X;
        int y = this.bookY + CLOSE_Y;
        boolean hover = inRect(mouseX, mouseY, x, y, CLOSE_W, CLOSE_W);
        if (hover) {
            graphics.m_280509_(x, y, x + CLOSE_W, y + CLOSE_W, 0x44AA2222);
        }
        drawCentered(graphics, Component.m_237113_("×"), x + CLOSE_W / 2, y + 3,
                hover ? 0xAA2222 : 0x4A2E18);
    }

    private void drawTab(GuiGraphics graphics, int id, int mouseX, int mouseY) {
        int x = this.bookX + LEFT_PAGE_X + id * TAB_W;
        int y = this.bookY + TAB_Y;
        int w = TAB_W;
        boolean active = this.tab == id;
        if (active) {
            graphics.m_280509_(x, y, x + w, y + 12, 0x33C9A86A);
        } else if (inRect(mouseX, mouseY, x, y, w, 12)) {
            graphics.m_280509_(x, y, x + w, y + 12, 0x22FFFFFF);
        }
        String key = id == 0
                ? "gui.goety_finesse.grimoire.tab.individuals"
                : "gui.goety_finesse.grimoire.tab.species";
        drawCentered(graphics, Component.m_237115_(key), x + w / 2, y + 2,
                active ? 0x2A1A0E : 0x6B5538);
    }

    private void drawRecordedList(GuiGraphics graphics, int mouseX, int mouseY) {
        List<GrimoireEntry> list = this.tab == 0 ? this.entities : this.types;
        Font font = this.f_96547_;
        int x = this.bookX + LEFT_TEXT_X;
        int y0 = this.bookY + LEFT_LIST_Y;
        if (list.isEmpty()) {
            drawCentered(graphics, Component.m_237115_("gui.goety_finesse.grimoire.empty"),
                    this.bookX + LEFT_CENTER, y0 + 14, 0x6B5538);
        } else {
            int start = this.leftPage * ROWS;
            for (int row = 0; row < ROWS; row++) {
                int index = start + row;
                if (index >= list.size()) {
                    break;
                }
                GrimoireEntry entry = list.get(index);
                int y = y0 + row * ROW_H;
                if (inRect(mouseX, mouseY, x - 1, y, LEFT_REMOVE_X + 16, ROW_H - 1)) {
                    graphics.m_280509_(x - 1, y, x + LEFT_REMOVE_X + 16, y + ROW_H - 1, 0x22FFFFFF);
                }
                drawText(graphics, truncate(entry.name, LEFT_TEXT_W), x, y + 2, 0x2A1A0E);
                boolean hoverRemove = inRect(mouseX, mouseY, x + LEFT_REMOVE_X, y, 14, ROW_H - 1);
                if (hoverRemove) {
                    graphics.m_280509_(x + LEFT_REMOVE_X, y, x + LEFT_REMOVE_X + 14, y + ROW_H - 1, 0x44AA2222);
                }
                drawCentered(graphics, Component.m_237113_("×"),
                        x + LEFT_REMOVE_X + 7, y + 2, hoverRemove ? 0xAA2222 : 0x7A5A3A);
            }
        }
        int pages = Math.max(1, (list.size() + ROWS - 1) / ROWS);
        drawPaging(graphics, this.bookX + LEFT_CENTER, this.leftPage, pages, mouseX, mouseY,
                this.bookY + PAGING_Y);
    }

    private void drawRightPanel(GuiGraphics graphics, int mouseX, int mouseY, Font font) {
        int bx = this.bookX;
        int by = this.bookY;
        String headingKey = this.tab == 0
                ? "gui.goety_finesse.grimoire.nearby"
                : "gui.goety_finesse.grimoire.add_species";
        drawCentered(graphics, Component.m_237115_(headingKey), bx + RIGHT_CENTER, by + 8, 0x2A1A0E);
        if (this.tab == 0) {
            boolean hoverRefresh = inRect(mouseX, mouseY, bx + REFRESH_X, by + 5, REFRESH_W, 13);
            if (hoverRefresh) {
                graphics.m_280509_(bx + REFRESH_X, by + 5, bx + REFRESH_X + REFRESH_W, by + 18, 0x33C9A86A);
            }
            drawCentered(graphics, Component.m_237115_("gui.goety_finesse.grimoire.refresh"),
                    bx + REFRESH_X + REFRESH_W / 2, by + 8, hoverRefresh ? 0x2A1A0E : 0x6B5538);
        }

        List<GrimoireEntry> list = rightCandidates();
        int y0 = by + LEFT_LIST_Y;
        if (list.isEmpty()) {
            String emptyKey = this.tab == 0
                    ? "gui.goety_finesse.grimoire.empty_nearby"
                    : "gui.goety_finesse.grimoire.empty_candidates";
            drawCentered(graphics, Component.m_237115_(emptyKey), bx + RIGHT_CENTER, y0 + 14, 0x6B5538);
        } else {
            int start = this.rightPage * ROWS;
            for (int row = 0; row < ROWS; row++) {
                int index = start + row;
                if (index >= list.size()) {
                    break;
                }
                GrimoireEntry entry = list.get(index);
                int y = y0 + row * ROW_H;
                if (inRect(mouseX, mouseY, bx + RIGHT_TEXT_X - 1, y, RIGHT_ADD_X - RIGHT_TEXT_X + 16, ROW_H - 1)) {
                    graphics.m_280509_(bx + RIGHT_TEXT_X - 1, y,
                            bx + RIGHT_ADD_X + 14, y + ROW_H - 1, 0x22FFFFFF);
                }
                String text = entry.name;
                if (this.tab == 0) {
                    text = entry.name + " (" + Component.m_237110_(
                            "gui.goety_finesse.grimoire.distance", entry.detail).getString() + ")";
                }
                drawText(graphics, truncate(text, RIGHT_TEXT_W), bx + RIGHT_TEXT_X, y + 2, 0x2A1A0E);
                boolean hoverAdd = inRect(mouseX, mouseY, bx + RIGHT_ADD_X, y, 14, ROW_H - 1);
                if (hoverAdd) {
                    graphics.m_280509_(bx + RIGHT_ADD_X, y, bx + RIGHT_ADD_X + 14, y + ROW_H - 1, 0x4422AA44);
                }
                drawCentered(graphics, Component.m_237113_("+"),
                        bx + RIGHT_ADD_X + 7, y + 2, hoverAdd ? 0x228822 : 0x5A4A22);
            }
        }
        int pages = Math.max(1, (list.size() + ROWS - 1) / ROWS);
        drawPaging(graphics, bx + RIGHT_CENTER, this.rightPage, pages, mouseX, mouseY,
                by + PAGING_Y);
    }

    private void drawPaging(GuiGraphics graphics, int centerX, int page, int pages,
                            int mouseX, int mouseY, int y) {
        int prevX = centerX - PAGING_ARROW_OFFSET - 7;
        int nextX = centerX + PAGING_ARROW_OFFSET - 7;
        boolean hoverPrev = inRect(mouseX, mouseY, prevX, y, 14, 12);
        boolean hoverNext = inRect(mouseX, mouseY, nextX, y, 14, 12);
        if (hoverPrev && page > 0) {
            graphics.m_280509_(prevX, y, prevX + 14, y + 12, 0x33C9A86A);
        }
        if (hoverNext && page + 1 < pages) {
            graphics.m_280509_(nextX, y, nextX + 14, y + 12, 0x33C9A86A);
        }
        drawCentered(graphics, Component.m_237113_("<"), prevX + 7, y + 2,
                page > 0 ? 0x2A1A0E : 0xB9A98A);
        drawCentered(graphics, Component.m_237113_(">"), nextX + 7, y + 2,
                page + 1 < pages ? 0x2A1A0E : 0xB9A98A);
        Component pageText = Component.m_237113_((page + 1) + "/" + pages);
        drawCentered(graphics, pageText, centerX, y + 2, 0x6B5538);
    }

    private List<GrimoireEntry> rightCandidates() {
        if (this.tab == 0) {
            return this.nearby;
        }
        Set<String> recorded = new HashSet<>();
        for (GrimoireEntry entry : this.types) {
            recorded.add(entry.id);
        }
        List<GrimoireEntry> result = new ArrayList<>();
        for (GrimoireEntry entry : this.allTypes) {
            if (recorded.contains(entry.id)) {
                continue;
            }
            if (!this.search.isEmpty()) {
                String name = entry.name.toLowerCase(Locale.ROOT);
                String id = entry.id.toLowerCase(Locale.ROOT);
                if (!name.contains(this.search) && !id.contains(this.search)) {
                    continue;
                }
            }
            result.add(entry);
        }
        return result;
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (super.m_6375_(mouseX, mouseY, button)) {
            return true;
        }
        if (button != 0) {
            if (button == 1 && !inRect((int) mouseX, (int) mouseY,
                    this.bookX, this.bookY, BOOK_W, BOOK_H)) {
                this.m_7379_();
                return true;
            }
            return false;
        }
        int mx = (int) mouseX;
        int my = (int) mouseY;
        int bx = this.bookX;
        int by = this.bookY;

        if (inRect(mx, my, bx + CLOSE_X, by + CLOSE_Y, CLOSE_W, CLOSE_W)) {
            this.m_7379_();
            return true;
        }
        if (inRect(mx, my, bx + LEFT_PAGE_X, by + TAB_Y, TAB_W, 12)) {
            setTab(0);
            return true;
        }
        if (inRect(mx, my, bx + LEFT_PAGE_X + TAB_W, by + TAB_Y, TAB_W, 12)) {
            setTab(1);
            return true;
        }

        List<GrimoireEntry> recorded = this.tab == 0 ? this.entities : this.types;
        int leftStart = this.leftPage * ROWS;
        for (int row = 0; row < ROWS; row++) {
            int index = leftStart + row;
            if (index >= recorded.size()) {
                break;
            }
            int y = by + LEFT_LIST_Y + row * ROW_H;
            if (inRect(mx, my, bx + LEFT_TEXT_X + LEFT_REMOVE_X, y, 14, ROW_H - 1)) {
                sendAction(this.tab == 0 ? GrimoireServer.REMOVE_ENTITY : GrimoireServer.REMOVE_TYPE,
                        recorded.get(index).id);
                return true;
            }
        }

        List<GrimoireEntry> candidates = rightCandidates();
        int rightStart = this.rightPage * ROWS;
        int rightY0 = by + LEFT_LIST_Y;
        for (int row = 0; row < ROWS; row++) {
            int index = rightStart + row;
            if (index >= candidates.size()) {
                break;
            }
            int y = rightY0 + row * ROW_H;
            if (inRect(mx, my, bx + RIGHT_ADD_X, y, 14, ROW_H - 1)) {
                sendAction(this.tab == 0 ? GrimoireServer.ADD_ENTITY : GrimoireServer.ADD_TYPE,
                        candidates.get(index).id);
                return true;
            }
        }

        if (this.tab == 0 && inRect(mx, my, bx + REFRESH_X, by + 5, REFRESH_W, 13)) {
            sendAction(GrimoireServer.REFRESH, "");
            return true;
        }

        int leftPages = Math.max(1, (recorded.size() + ROWS - 1) / ROWS);
        if (inRect(mx, my, bx + LEFT_CENTER - PAGING_ARROW_OFFSET - 7, by + PAGING_Y, 14, 12)
                && this.leftPage > 0) {
            this.leftPage--;
            return true;
        }
        if (inRect(mx, my, bx + LEFT_CENTER + PAGING_ARROW_OFFSET - 7, by + PAGING_Y, 14, 12)
                && this.leftPage + 1 < leftPages) {
            this.leftPage++;
            return true;
        }
        int rightPages = Math.max(1, (candidates.size() + ROWS - 1) / ROWS);
        if (inRect(mx, my, bx + RIGHT_CENTER - PAGING_ARROW_OFFSET - 7, by + PAGING_Y, 14, 12)
                && this.rightPage > 0) {
            this.rightPage--;
            return true;
        }
        if (inRect(mx, my, bx + RIGHT_CENTER + PAGING_ARROW_OFFSET - 7, by + PAGING_Y, 14, 12)
                && this.rightPage + 1 < rightPages) {
            this.rightPage++;
            return true;
        }
        return false;
    }

    private void setTab(int newTab) {
        if (this.tab == newTab) {
            return;
        }
        this.tab = newTab;
        this.leftPage = 0;
        this.rightPage = 0;
        if (this.searchBox != null) {
            boolean speciesTab = newTab == 1;
            this.searchBox.f_93623_ = speciesTab;
            this.searchBox.f_93624_ = speciesTab;
            if (!speciesTab) {
                this.searchBox.m_93692_(false);
            }
        }
    }

    private void sendAction(int action, String value) {
        ModNetwork.CHANNEL.sendToServer(
                new com.goetyfocusrevert.network.C2SGrimoireAction(this.kind.id(), action, value));
    }

    private void clampPages() {
        List<GrimoireEntry> recorded = this.tab == 0 ? this.entities : this.types;
        int leftPages = Math.max(1, (recorded.size() + ROWS - 1) / ROWS);
        if (this.leftPage >= leftPages) {
            this.leftPage = leftPages - 1;
        }
        int rightPages = Math.max(1, (rightCandidates().size() + ROWS - 1) / ROWS);
        if (this.rightPage >= rightPages) {
            this.rightPage = rightPages - 1;
        }
        if (this.leftPage < 0) {
            this.leftPage = 0;
        }
        if (this.rightPage < 0) {
            this.rightPage = 0;
        }
    }

    @Override
    public boolean m_7933_(int keyCode, int scanCode, int modifiers) {
        if (this.tab != 1 && this.searchBox != null && this.searchBox.m_93696_()) {
            this.searchBox.m_93692_(false);
        }
        return super.m_7933_(keyCode, scanCode, modifiers);
    }

    private String truncate(String text, int maxWidth) {
        return this.f_96547_.m_92837_(text, maxWidth, false);
    }

    private void drawText(GuiGraphics graphics, String text, int x, int y, int color) {
        graphics.m_280056_(this.f_96547_, text, x, y, color, false);
    }

    private void drawText(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.m_280614_(this.f_96547_, text, x, y, color, false);
    }

    private void drawCentered(GuiGraphics graphics, Component text, int centerX, int y, int color) {
        drawText(graphics, text, centerX - this.f_96547_.m_92852_(text) / 2, y, color);
    }

    private static boolean inRect(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
