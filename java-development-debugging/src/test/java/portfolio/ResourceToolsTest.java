package portfolio;

import org.hl7.fhir.r4.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResourceToolsTest {
    @Test void editsAreIsolated() {
        var name = new HumanName().setUse(HumanName.NameUse.OFFICIAL).addGiven("Example");
        var source = ResourceTools.patient("sample", new Identifier().setValue("demo"), name);
        var edited = ResourceTools.withOfficialName(source, "Updated");
        assertEquals("sample", ResourceTools.id(edited).orElseThrow());
        assertEquals("Example", source.getNameFirstRep().getGivenAsSingleString());
        assertEquals("Updated", edited.getNameFirstRep().getGivenAsSingleString());
        var observation = new Observation();
        var copy = ResourceTools.withCode(observation, new Coding().setCode("demo"));
        assertFalse(observation.hasCode());
        assertEquals("demo", copy.getCode().getCodingFirstRep().getCode());
    }

    @Test void mixedBundle() {
        var page = new Bundle();
        assertTrue(ResourceTools.nextPage(page).isEmpty());
        page.addLink().setRelation("next").setUrl("urn:example:page2");
        assertEquals("urn:example:page2", ResourceTools.nextPage(page).orElseThrow());
        page.addEntry().setResource(new Observation());
        page.addEntry().setResource(new Patient());
        page.addEntry().setResource(new Patient().setDeceased(new BooleanType(false)));
        page.addEntry().setResource(new Patient().setDeceased(new BooleanType(true)));
        page.addEntry().setResource(new Patient().setDeceased(new DateTimeType("2000-01-01")));
        assertEquals(2, ResourceTools.explicitlyDeceased(page).size());
    }
}
