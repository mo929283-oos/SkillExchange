/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package TechnicalSkill;
import com.mycompany.skillsexchange.Skill;
/**
 *
 * @author Eslam
 */
public class TechnicalSkill extends Skill {
    public TechnicalSkill(int skillId, String skillName) {
        super(skillId, skillName);
    }

    @Override
    public String getSkillCategory() {
        return "Technical";
    }
}
