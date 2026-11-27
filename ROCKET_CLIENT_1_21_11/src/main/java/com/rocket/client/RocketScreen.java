package com.rocket.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;

public final class RocketScreen extends Screen {
    private int selectedCategory = 0;
    private int scroll = 0;
    private RocketModule selectedModule;
    private String search = "";
    private boolean editingSearch = false;
    private boolean draggingSlider = false;

    private static final int BG = 0xF20A0B12;
    private static final int PANEL = 0xF2141622;
    private static final int PANEL2 = 0xF21B1E2C;
    private static final int PURPLE = 0xFF9B7BFF;
    private static final int TEXT = 0xFFF0F0F7;
    private static final int MUTED = 0xFF999BAE;
    private static final int GREEN = 0xFF7EE0B5;

    public RocketScreen() { super(Component.literal("ROCKET CLIENT")); }

    @Override
    protected void init() {
        super.init();
        if (selectedModule == null) {
            List<RocketModule> list = RocketRegistry.byCategory(RocketRegistry.CATEGORIES.get(selectedCategory));
            if (!list.isEmpty()) selectedModule = list.get(0);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        int w = Math.min(940, width - 32);
        int h = Math.min(570, height - 32);
        int x = (width - w) / 2, y = (height - h) / 2;

        g.fill(x, y, x+w, y+h, BG);
        g.fill(x, y, x+178, y+h, PANEL);
        g.fill(x+178, y, x+w, y+54, PANEL);
        g.fill(x+178, y+54, x+w-250, y+h, 0xE90E1018);
        g.fill(x+w-250, y+54, x+w, y+h, PANEL);

        g.drawString(font, "ROCKET", x+18, y+17, TEXT);
        g.drawString(font, "CLIENT  /  1.21.11", x+18, y+34, MUTED);
        g.fill(x+14, y+53, x+164, y+54, PURPLE);

        g.drawString(font, "MODULES", x+18, y+70, MUTED);
        for (int i=0; i<RocketRegistry.CATEGORIES.size(); i++) {
            int cy = y+91+i*27;
            boolean active = i == selectedCategory;
            if (active) g.fill(x+9, cy-5, x+168, cy+18, 0xFF302747);
            g.drawString(font, RocketRegistry.CATEGORIES.get(i), x+19, cy, active ? TEXT : MUTED);
            int count = RocketRegistry.byCategory(RocketRegistry.CATEGORIES.get(i)).size();
            g.drawString(font, Integer.toString(count), x+147, cy, 0xFF77798B);
        }

        g.drawString(font, "ROCKET CLIENT  /  " + RocketRegistry.CATEGORIES.get(selectedCategory).toUpperCase(Locale.ROOT),
            x+198, y+17, TEXT);
        g.drawString(font, "750 configurable entries  •  Right Shift to toggle", x+198, y+34, MUTED);

        int listX=x+194, listY=y+76, listW=w-464;
        g.fill(listX, listY-25, listX+listW, listY-3, PANEL2);
        g.drawString(font, "Search modules: " + (search.isEmpty() ? "click here" : search) + (editingSearch ? "_" : ""),
            listX+8, listY-19, MUTED);

        List<RocketModule> modules = filteredModules();
        int rowH=29, visible=Math.max(1,(h-110)/rowH);
        if (scroll > Math.max(0, modules.size()-visible)) scroll=Math.max(0, modules.size()-visible);
        for (int i=scroll; i<Math.min(modules.size(),scroll+visible); i++) {
            RocketModule m=modules.get(i);
            int ry=listY+(i-scroll)*rowH;
            boolean hover=mouseX>=listX && mouseX<=listX+listW && mouseY>=ry && mouseY<=ry+24;
            if (m==selectedModule) g.fill(listX,ry,listX+listW,ry+24,0xFF282238);
            else if (hover) g.fill(listX,ry,listX+listW,ry+24,0xFF1D202D);
            g.drawString(font,m.name,listX+8,ry+8,m.enabled?TEXT:MUTED);
            g.fill(listX+listW-27,ry+7,listX+listW-8,ry+18,m.enabled?GREEN:0xFF55596A);
            g.drawString(font,m.enabled?"ON":"OFF",listX+listW-54,ry+8,m.enabled?GREEN:MUTED);
            if (hover) selectedModule=m;
        }

        int rx=x+w-238, rw=222;
        g.drawString(font,"MODULE DETAILS",rx+12,y+72,MUTED);
        if (selectedModule!=null) {
            g.drawString(font,selectedModule.name,rx+12,y+96,TEXT);
            drawWrapped(g,selectedModule.description,rx+12,y+119,rw-24,MUTED);
            int sy=y+205;
            g.drawString(font,"STATE",rx+12,sy,TEXT);
            g.drawString(font,selectedModule.enabled?"ENABLED":"DISABLED",rx+rw-88,sy,selectedModule.enabled?GREEN:MUTED);
            g.drawString(font,"INTENSITY",rx+12,sy+32,MUTED);
            g.fill(rx+12,sy+54,rx+rw-12,sy+59,0xFF414456);
            int knob=rx+12+(int)((rw-24)*(selectedModule.intensity/5.0));
            g.fill(knob-3,sy+50,knob+3,sy+63,PURPLE);
            g.drawString(font,String.format(Locale.ROOT,"%.1f",selectedModule.intensity),rx+rw-38,sy+32,TEXT);
            g.drawString(font,"COLOR  #" + String.format("%06X",selectedModule.color),rx+12,sy+85,TEXT);
            g.fill(rx+12,sy+105,rx+rw-12,sy+125,0xFF000000 | selectedModule.color);
            g.drawString(font,"KEYBIND  " + selectedModule.keybind,rx+12,sy+145,MUTED);
            g.drawString(font,"Click row: toggle  •  Slider: intensity",rx+12,y+h-42,MUTED);
            g.drawString(font,"Settings save automatically",rx+12,y+h-25,MUTED);
        }

        g.drawString(font,"ROCKET  •  LOCAL CLIENT UI",x+18,y+h-24,MUTED);
        g.drawString(font,"ESC  Close",x+w-82,y+h-24,MUTED);
        super.render(g,mouseX,mouseY,partialTick);
    }

    private List<RocketModule> filteredModules() {
        String category=RocketRegistry.CATEGORIES.get(selectedCategory);
        String q=search.toLowerCase(Locale.ROOT);
        return RocketRegistry.byCategory(category).stream()
            .filter(m -> q.isEmpty() || m.name.toLowerCase(Locale.ROOT).contains(q))
            .toList();
    }

    private void drawWrapped(GuiGraphics g,String text,int x,int y,int maxWidth,int color) {
        StringBuilder line=new StringBuilder();
        int yy=y;
        for(String word:text.split(" ")) {
            String test=line.isEmpty()?word:line+" "+word;
            if(font.width(test)>maxWidth && !line.isEmpty()) {
                g.drawString(font,line.toString(),x,yy,color); yy+=12; line=new StringBuilder(word);
            } else line=new StringBuilder(test);
        }
        if(!line.isEmpty()) g.drawString(font,line.toString(),x,yy,color);
    }

    @Override
    public boolean mouseClicked(double mx,double my,int button) {
        int w=Math.min(940,width-32),h=Math.min(570,height-32);
        int x=(width-w)/2,y=(height-h)/2;
        if(mx>=x+8 && mx<=x+172 && my>=y+86 && my<=y+86+RocketRegistry.CATEGORIES.size()*27) {
            int idx=(int)((my-(y+86))/27);
            if(idx>=0 && idx<RocketRegistry.CATEGORIES.size()) {
                selectedCategory=idx; scroll=0;
                selectedModule=RocketRegistry.byCategory(RocketRegistry.CATEGORIES.get(idx)).get(0);
                return true;
            }
        }
        int listX=x+194,listY=y+76,listW=w-464,rowH=29;
        if(mx>=listX && mx<=listX+listW && my>=listY-25 && my<=listY-3) {
            editingSearch=true; return true;
        }
        if(mx>=listX && mx<=listX+listW && my>=listY) {
            int idx=scroll+(int)((my-listY)/rowH);
            List<RocketModule> modules=filteredModules();
            if(idx>=0 && idx<modules.size()) {
                selectedModule=modules.get(idx);
                selectedModule.enabled=!selectedModule.enabled;
                RocketConfig.save();
                return true;
            }
        }
        if(selectedModule!=null) {
            int rx=x+w-238,sy=y+76+205;
            if(mx>=rx+12 && mx<=rx+w-12 && my>=sy+47 && my<=sy+68) {
                selectedModule.intensity=Math.max(0,Math.min(5,(mx-(rx+12))/(double)196*5));
                RocketConfig.save(); return true;
            }
            if(mx>=rx+12 && mx<=rx+210 && my>=sy+100 && my<=sy+130) {
                int palette[]={0xA78BFA,0x7DD3FC,0x7EE0B5,0xF9A8D4,0xFBBF24,0xF87171};
                int at=(int)((mx-(rx+12))/198*palette.length);
                selectedModule.color=palette[Math.max(0,Math.min(palette.length-1,at))];
                RocketConfig.save(); return true;
            }
        }
        return super.mouseClicked(mx,my,button);
    }

    @Override
    public boolean charTyped(char codePoint,int modifiers) {
        if(editingSearch) {
            if(codePoint>=32 && codePoint<127) search+=codePoint;
            return true;
        }
        return super.charTyped(codePoint,modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode,int scanCode,int modifiers) {
        if(editingSearch && keyCode==256) { editingSearch=false; search=""; return true; }
        if(editingSearch && keyCode==259) {
            if(!search.isEmpty()) search=search.substring(0,search.length()-1);
            return true;
        }
        if(keyCode==256) { RocketConfig.save(); onClose(); return true; }
        if(keyCode==264) { scroll++; return true; }
        if(keyCode==265) { scroll=Math.max(0,scroll-1); return true; }
        return super.keyPressed(keyCode,scanCode,modifiers);
    }

    @Override
    public void onClose() {
        RocketConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
