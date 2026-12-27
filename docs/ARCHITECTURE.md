# Krikbuzz Live — Architecture

## Data & Realtime Flow
1. **Ball Simulator & Sequence Ordering:** `MatchSimulator` ticks every 3 seconds on match `demo`, atomically incrementing `currentSeq` in PostgreSQL and broadcasting JSON messages (`{"type":"ball","seq":...}`) via `MatchWebSocketHandler`.
2. **Zero-Drop Catch-Up Replay:** When a client connects or reconnects to `/ws?matchId=<id>&since=<seq>`, the server synchronizes on the session, replays all stored deliveries with `seq > since` in ascending order, and then registers the session for live broadcasts.
3. **Over Prediction Scoring:** Predictions are locked once `legalBalls > over * 6` in the target innings. On the 6th legal ball of each over, `PredictionService` calculates the actual run bucket (`0-5`, `6-10`, `11+`), awards 10 or 3 points, and broadcasts updated leaderboard standings.
4. **Non-Blocking AI & Moderation:** Ball commentary runs asynchronously (`@Async`) after the ball is broadcast so live delivery latency stays under 1 second. Chat messages pass through a sliding-window rate limiter (5 msgs / 10s → `HTTP 429`) and AI toxicity check (`HTTP 422`).
