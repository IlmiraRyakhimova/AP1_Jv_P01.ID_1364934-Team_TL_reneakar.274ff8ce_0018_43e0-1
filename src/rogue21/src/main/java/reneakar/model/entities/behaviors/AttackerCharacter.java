package reneakar.model.entities.behaviors;
import reneakar.model.entities.Character;
import reneakar.model.entities.enemies.Enemy;


public interface AttackerCharacter {

    boolean canAttack(Character target);


    void attack(Character target);

}


