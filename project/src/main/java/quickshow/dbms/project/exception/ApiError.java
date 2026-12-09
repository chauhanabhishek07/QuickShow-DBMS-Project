
package quickshow.dbms.project.exception;

public record ApiError(
        int status,
        String error,
        String message
) {

}