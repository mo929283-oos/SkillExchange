/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PersonalSkill;

import com.mycompany.skillsexchange.Skill;

/**
 *
 * @author Eslam
 */
public class PersonalSkill extends Skill {
    public PersonalSkill(int skillId, String skillName) {
        super(skillId, skillName);
    }

    @Override
    public String getSkillCategory() {
        return "Personal";
    }
}
