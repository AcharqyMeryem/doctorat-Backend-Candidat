package ma.usmba.doctorat.dto;

import java.util.List;

/** Format des listes attendu par le frontend : {count, next, previous, results}. */
public record PageResult<T>(long count, String next, String previous, List<T> results) {
    public static <T> PageResult<T> of(List<T> list) {
        return new PageResult<>(list.size(), null, null, list);
    }
}
