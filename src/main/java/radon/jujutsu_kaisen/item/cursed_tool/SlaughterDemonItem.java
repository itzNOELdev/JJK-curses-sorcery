package radon.jujutsu_kaisen.item.cursed_tool;


import radon.jujutsu_kaisen.data.sorcerer.SorcererGrade;
import radon.jujutsu_kaisen.item.CursedToolItem;

public class SlaughterDemonItem extends CursedToolItem {
    public SlaughterDemonItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public SorcererGrade getGrade() {
        return SorcererGrade.GRADE_4;
    }
}
