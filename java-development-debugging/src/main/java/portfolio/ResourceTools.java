package portfolio;

import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.*;

/** Small in-memory transformations. All edits operate on copies. */
public final class ResourceTools {
    private ResourceTools() {}

    public static Optional<String> id(Resource resource) {
        return Optional.ofNullable(resource.getIdElement().getIdPart());
    }

    public static Observation withCode(Observation source, Coding coding) {
        Observation result = source.copy();
        result.setCode(new CodeableConcept().addCoding(coding.copy()));
        return result;
    }

    public static Patient withOfficialName(Patient source, String given) {
        Patient result = source.copy();
        result.getName().stream()
            .filter(n -> n.getUse() == HumanName.NameUse.OFFICIAL)
            .findFirst().ifPresent(n -> {
                n.getGiven().clear();
                n.addGiven(given);
            });
        return result;
    }

    public static Patient patient(String id, Identifier identifier, HumanName name) {
        Patient patient = new Patient();
        patient.setId(id);
        patient.addIdentifier(identifier.copy());
        patient.addName(name.copy());
        return patient;
    }

    public static Optional<String> nextPage(Bundle bundle) {
        return bundle.getLink().stream()
            .filter(link -> "next".equals(link.getRelation()) && link.hasUrl())
            .map(Bundle.BundleLinkComponent::getUrl).findFirst();
    }

    public static List<Patient> explicitlyDeceased(Bundle bundle) {
        return bundle.getEntry().stream().map(Bundle.BundleEntryComponent::getResource)
            .filter(Patient.class::isInstance).map(Patient.class::cast)
            .filter(p -> p.getDeceased() instanceof DateTimeType dt && dt.hasValue()
                || p.getDeceased() instanceof BooleanType flag && Boolean.TRUE.equals(flag.getValue()))
            .map(Patient::copy).toList();
    }
}
