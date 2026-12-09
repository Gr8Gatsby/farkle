import Foundation

extension Game {
    /// The final-round trigger wins a tie at the highest score, regardless of seat.
    /// Other ties retain seat order so rankings remain stable across renders.
    var rankedPlayers: [Player] {
        orderedPlayers.sorted { lhs, rhs in
            if lhs.bankedScore != rhs.bankedScore { return lhs.bankedScore > rhs.bankedScore }
            if lhs.id == finalRoundTriggeredByPlayerID { return rhs.id != finalRoundTriggeredByPlayerID }
            if rhs.id == finalRoundTriggeredByPlayerID { return false }
            return lhs.orderIndex < rhs.orderIndex
        }
    }
}
