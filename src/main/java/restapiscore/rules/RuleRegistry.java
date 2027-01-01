package restapiscore.rules;

import restapiscore.rules.dim1.R11PathHasNoCRUDVerb;
import restapiscore.rules.dim1.R12CollectionAsPluralNoun;
import restapiscore.rules.dim1.R13PathLowercaseNoUnderscoreTrailSlashFileExt;
import restapiscore.rules.dim2.*;
import restapiscore.rules.dim3.R31ErrorResponseWithSchema;
import restapiscore.rules.dim3.R32ErrorResponsesShareSchema;
import restapiscore.rules.dim3.R33ErrorSchemaWithCodeAndMessage;
import restapiscore.rules.dim3.R34ErrorResponseMediaType;
import restapiscore.rules.dim4.R41VersionVisible;
import restapiscore.rules.dim4.R42UniformVersionApproach;
import restapiscore.rules.dim4.R43OldVersionDeprecated;
import restapiscore.rules.dim5.R51OperationDescribed;
import restapiscore.rules.dim5.R52ParameterDescribed;
import restapiscore.rules.dim5.R53OperationHasExample;
import restapiscore.rules.dim5.R54InfoDescribed;
import restapiscore.rules.dim6.R61NoAccessTokenInQuery;
import restapiscore.rules.dim6.R62SecuredOperationWith401And403;
import restapiscore.rules.dim6.R63ServersUseHttps;
import restapiscore.rules.dim8.R81SuccessWithCacheHeaders;
import restapiscore.rules.dim8.R82NotModifiedOnConditionalGet;
import restapiscore.rules.dim9.R91ResponseWithLinks;
import restapiscore.rules.dim9.R92EntryPointExists;

import java.util.List;

/**
 * The complete rule catalogue in catalogue order.
 */
public class RuleRegistry {

    /**
     * Returns all rules in catalogue order.
     *
     * @return all rules in catalogue order
     */
    public static List<Rule> all() {
        return List.of(
                new R11PathHasNoCRUDVerb(),
                new R12CollectionAsPluralNoun(),
                new R13PathLowercaseNoUnderscoreTrailSlashFileExt(),
                new R21GetHasNoReqBody(),
                new R22GetNotForChange(),
                new R23PostCreateWith201(),
                new R24SuccessCodesFitBody(),
                new R25ClientErrorsFitReqParams(),
                new R31ErrorResponseWithSchema(),
                new R32ErrorResponsesShareSchema(),
                new R33ErrorSchemaWithCodeAndMessage(),
                new R34ErrorResponseMediaType(),
                new R41VersionVisible(),
                new R42UniformVersionApproach(),
                new R43OldVersionDeprecated(),
                new R51OperationDescribed(),
                new R52ParameterDescribed(),
                new R53OperationHasExample(),
                new R54InfoDescribed(),
                new R61NoAccessTokenInQuery(),
                new R62SecuredOperationWith401And403(),
                new R63ServersUseHttps(),
                new R81SuccessWithCacheHeaders(),
                new R82NotModifiedOnConditionalGet(),
                new R91ResponseWithLinks(),
                new R92EntryPointExists()
        );
    }
}
