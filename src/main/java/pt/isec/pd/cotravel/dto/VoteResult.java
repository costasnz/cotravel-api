package pt.isec.pd.cotravel.dto;


public record VoteResult(
        int approve,
        int reject,
        int abstain
) {
}
