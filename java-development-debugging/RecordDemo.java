import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Small offline model for exploring typed fields and pagination with synthetic data.
public class RecordDemo {
    sealed interface Status permits Flag, RecordedDate, Unknown {}
    record Flag(boolean value) implements Status {}
    record RecordedDate(LocalDate value) implements Status {}
    record Unknown() implements Status {}

    record Entry(String id, Status status) {
        boolean explicitlyDeceased() {
            return status instanceof RecordedDate date && date.value() != null
                || status instanceof Flag flag && flag.value();
        }
    }

    record Page(List<Entry> entries, Map<String,String> links) {
        Optional<String> next() {
            return Optional.ofNullable(links.get("next"));
        }
        List<String> matchingIds() {
            return entries.stream().filter(Entry::explicitlyDeceased).map(Entry::id).toList();
        }
    }

    public static void main(String[] args) {
        Page first = new Page(List.of(
            new Entry("demo-1", new Flag(false)),
            new Entry("demo-2", new RecordedDate(LocalDate.of(2020, 1, 2))),
            new Entry("demo-3", new Unknown()),
            new Entry("demo-4", new Flag(true))
        ), Map.of("next", "page-2"));
        Page last = new Page(List.of(), Map.of("previous", "page-1"));
        if (!first.matchingIds().equals(List.of("demo-2", "demo-4"))
                || !first.next().orElseThrow().equals("page-2")
                || last.next().isPresent() || !last.matchingIds().isEmpty()) {
            throw new AssertionError("Unexpected record or page result");
        }
        System.out.println("Matching IDs: " + first.matchingIds());
        System.out.println("Next page: " + first.next().orElseThrow());
    }
}
