const cells = [...document.querySelectorAll(".cell")];
const statusText = document.getElementById("status");
const xCard = document.getElementById("x-card");
const oCard = document.getElementById("o-card");
const oName = document.getElementById("o-name");
const resetButton = document.getElementById("reset");
const modeSelect = document.getElementById("mode");

// Each browser gets its own game on the server.
let gameId;
try { gameId = localStorage.getItem("gameId"); } catch { /* storage unavailable */ }
if (!gameId) {
  gameId = crypto.randomUUID();
  try { localStorage.setItem("gameId", gameId); } catch { /* ignore */ }
}
const headers = { "X-Game-Id": gameId, "Content-Type": "application/json" };

function render(state) {
  cells.forEach((cell, index) => {
    const value = state.board[index];
    cell.textContent = value || "";
    cell.className = "cell" + (value ? ` ${value.toLowerCase()}` : "") +
      (state.line && state.line.includes(index) ? " winner" : "");
    cell.disabled = Boolean(value) || Boolean(state.winner) || state.draw;
  });

  modeSelect.value = state.vsComputer ? "ai" : "two";
  oName.textContent = state.vsComputer ? "Computer" : "Player O";
  xCard.classList.toggle("active", !state.winner && !state.draw && state.currentPlayer === "X");
  oCard.classList.toggle("active", !state.winner && !state.draw && state.currentPlayer === "O");

  if (state.winner) statusText.textContent = state.vsComputer
    ? (state.winner === "X" ? "🎉 You win!" : "The computer wins!")
    : `🎉 Player ${state.winner} wins!`;
  else if (state.draw) statusText.textContent = "It's a draw. Good game!";
  else statusText.textContent = state.vsComputer ? "Your turn" : `Player ${state.currentPlayer}'s turn`;
}

async function call(url, options = {}) {
  const response = await fetch(url, { headers, ...options });
  const data = await response.json();
  if (!response.ok) throw new Error(data.error || "Request failed.");
  return data;
}

async function play(index) {
  try { render(await call("/api/move", { method: "POST", body: JSON.stringify({ index }) })); }
  catch (error) { statusText.textContent = error.message; }
}

async function newGame() {
  try { render(await call(`/api/reset?mode=${modeSelect.value}`, { method: "POST" })); }
  catch { statusText.textContent = "Could not restart. Please refresh the page."; }
}

cells.forEach(cell => cell.addEventListener("click", () => play(Number(cell.dataset.index))));
resetButton.addEventListener("click", newGame);
modeSelect.addEventListener("change", newGame);

call("/api/state").then(render).catch(error => { statusText.textContent = error.message; });
