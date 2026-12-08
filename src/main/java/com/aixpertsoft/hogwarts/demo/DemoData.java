package com.aixpertsoft.hogwarts.demo;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.Owl;
import com.aixpertsoft.hogwarts.entity.Professor;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.entity.Wand;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.hogwarts.repository.HouseRepository;
import com.aixpertsoft.hogwarts.repository.OwlRepository;
import com.aixpertsoft.hogwarts.repository.SpellRepository;
import com.aixpertsoft.hogwarts.repository.WizardRepository;
import com.aixpertsoft.hogwarts.repository.WizardSpellRepository;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.Startup;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The demo data, written at every start into the schema Hibernate has just created (drop-and-create): 4 houses,
 * professors, students (with 120 more, for paging), spells, who knows which spell, owls. Written with the
 * repositories' insertAll. @Dependent: the repositories (and their StatelessSessions) live only for this call.
 */
@Dependent
public class DemoData {

    private static final System.Logger LOG = System.getLogger(DemoData.class.getName());

    @Inject
    HouseRepository houses;

    @Inject
    WizardRepository wizards;

    @Inject
    SpellRepository spells;

    @Inject
    WizardSpellRepository wizardSpells;

    @Inject
    OwlRepository owls;

    @Transactional
    @ActivateRequestContext
    void load(@Observes Startup startup) {
        Map<String, House> house = new LinkedHashMap<>();
        for (House h : houses.insertAll(List.of(
                house("Gryffindor", "Godric Gryffindor", "LION", "Scarlet and gold", "Nearly Headless Nick"),
                house("Hufflepuff", "Helga Hufflepuff", "BADGER", "Yellow and black", "The Fat Friar"),
                house("Ravenclaw", "Rowena Ravenclaw", "EAGLE", "Blue and bronze", "The Grey Lady"),
                house("Slytherin", "Salazar Slytherin", "SNAKE", "Green and silver", "The Bloody Baron")))) {
            house.put(h.getName(), h);
        }

        List<Wizard> people = new ArrayList<>(List.of(
                professor("Minerva McGonagall", 1935, "Transfiguration", house.get("Gryffindor"), "CAT"),
                professor("Severus Snape", 1960, "Potions", house.get("Slytherin"), "DOE"),
                professor("Filius Flitwick", 1958, "Charms", house.get("Ravenclaw"), null),
                professor("Pomona Sprout", 1941, "Herbology", house.get("Hufflepuff"), null),
                student("Harry Potter", 1980, house.get("Gryffindor"), "STAG",
                        new Wand("Holly", "Phoenix feather", new BigDecimal("11"), LocalDate.of(1991, 7, 31), false)),
                student("Hermione Granger", 1979, house.get("Gryffindor"), "OTTER",
                        new Wand("Vine", "Dragon heartstring", new BigDecimal("10.75"), LocalDate.of(1991, 8, 1), false)),
                student("Ron Weasley", 1980, house.get("Gryffindor"), "JACK_RUSSELL_TERRIER",
                        new Wand("Willow", "Unicorn hair", new BigDecimal("14"), LocalDate.of(1993, 9, 1), false)),
                student("Draco Malfoy", 1980, house.get("Slytherin"), null,
                        new Wand("Hawthorn", "Unicorn hair", new BigDecimal("10"), LocalDate.of(1991, 8, 1), false)),
                student("Luna Lovegood", 1981, house.get("Ravenclaw"), "HARE", null),
                student("Cedric Diggory", 1977, house.get("Hufflepuff"), null, null)));
        people.get(4).setTrunk(Map.of("invisibilityCloak", true, "marauderMap", true));
        people.get(9).setSchoolStatus(SchoolStatus.GRADUATED);
        List<House> all = List.copyOf(house.values());
        for (int i = 1; i <= 120; i++) {   // enough rows for paging
            people.add(student("Student %03d".formatted(i), 1980 + i % 10, all.get(i % 4), null, null));
        }
        Map<String, Wizard> wizard = new LinkedHashMap<>();
        for (Wizard w : wizards.insertAll(people)) wizard.put(w.getName(), w);

        Map<String, Spell> spell = new LinkedHashMap<>();
        for (Spell s : spells.insertAll(List.of(
                spell("Expelliarmus", "Expelliarmus", SpellCategory.CHARM, false, 2, 2, null),
                spell("Lumos", "Lumos", SpellCategory.CHARM, false, 1, 1, null),
                spell("Alohomora", "Alohomora", SpellCategory.CHARM, false, 1, 1, null),
                spell("Levitation Charm", "Wingardium Leviosa", SpellCategory.CHARM, false, 1, 1, null),
                spell("Jelly-Legs Jinx", "Locomotor Wibbly", SpellCategory.JINX, false, 2, 3, null),
                spell("Sectumsempra", "Sectumsempra", SpellCategory.CURSE, false, 5, 6, wizard.get("Severus Snape")),
                spell("Levicorpus", "Levicorpus", SpellCategory.JINX, false, 3, 6, wizard.get("Severus Snape")),
                spell("Episkey", "Episkey", SpellCategory.HEALING, false, 2, 5, null),
                spell("Killing Curse", "Avada Kedavra", SpellCategory.CURSE, true, 5, 7, null),
                spell("Cruciatus Curse", "Crucio", SpellCategory.CURSE, true, 5, 7, null)))) {
            spell.put(s.getName(), s);
        }

        wizardSpells.insertAll(List.of(
                knows(wizard.get("Harry Potter"), spell.get("Expelliarmus"), 7, true),
                knows(wizard.get("Harry Potter"), spell.get("Lumos"), 5, false),
                knows(wizard.get("Harry Potter"), spell.get("Levicorpus"), 3, false),
                knows(wizard.get("Hermione Granger"), spell.get("Alohomora"), 8, false),
                knows(wizard.get("Hermione Granger"), spell.get("Levitation Charm"), 9, true),
                knows(wizard.get("Hermione Granger"), spell.get("Episkey"), 6, false),
                knows(wizard.get("Ron Weasley"), spell.get("Levitation Charm"), 4, true),
                knows(wizard.get("Draco Malfoy"), spell.get("Jelly-Legs Jinx"), 5, true),
                knows(wizard.get("Severus Snape"), spell.get("Sectumsempra"), 9, true),
                knows(wizard.get("Severus Snape"), spell.get("Levicorpus"), 9, false),
                knows(wizard.get("Filius Flitwick"), spell.get("Levitation Charm"), 9, true)));

        owls.insertAll(List.of(
                owl("Hedwig", "SNOWY", "White", "ACME-HEDWIG", wizard.get("Harry Potter")),
                owl("Errol", "GREAT_GREY", "Grey", "ACME-ERROL", wizard.get("Ron Weasley")),
                owl("Pigwidgeon", "SCOPS", "Grey", "ACME-PIG", wizard.get("Ron Weasley")),
                owl("Hermes", "BARN", "Brown", "ACME-HERMES", null)));

        LOG.log(System.Logger.Level.INFO, "Demo data: {0} houses, {1} wizards, {2} spells", house.size(), wizard.size(), spell.size());
    }

    private static House house(String name, String founder, String animal, String colors, String ghost) {
        House h = new House();
        h.setName(name);
        h.setFounder(founder);
        h.setAnimal(animal);
        h.setColors(colors);
        h.setGhost(ghost);
        return h;
    }

    private static Professor professor(String name, int born, String subject, House house, String patronus) {
        Professor p = new Professor();
        p.setName(name);
        p.setYearOfBirth(born);
        p.setSubject(subject);
        p.setHouse(house);
        p.setPatronus(patronus);
        return p;
    }

    private static Wizard student(String name, int born, House house, String patronus, Wand wand) {
        Wizard w = new Wizard();
        w.setName(name);
        w.setYearOfBirth(born);
        w.setEnrolledOn(LocalDate.of(born + 11, 9, 1));
        w.setHouse(house);
        w.setPatronus(patronus);
        w.setWand(wand);
        return w;
    }

    private static Spell spell(String name, String incantation, SpellCategory category, boolean unforgivable,
                               int difficulty, int year, Wizard inventor) {
        Spell s = new Spell();
        s.setName(name);
        s.setIncantation(incantation);
        s.setCategory(category);
        s.setUnforgivable(unforgivable);
        s.setDifficulty(difficulty);
        s.setTaughtInYear(year);
        s.setInventedBy(inventor);
        return s;
    }

    private static WizardSpell knows(Wizard wizard, Spell spell, int level, boolean favourite) {
        WizardSpell ws = new WizardSpell();
        ws.setWizard(wizard);
        ws.setSpell(spell);
        ws.setLevel(level);
        ws.setFavourite(favourite);
        return ws;
    }

    private static Owl owl(String name, String breed, String plumage, String ring, Wizard owner) {
        Owl o = new Owl();
        o.setName(name);
        o.setBreed(breed);
        o.setPlumage(plumage);
        o.setRingNumber(ring);
        o.setOwner(owner);
        return o;
    }
}
