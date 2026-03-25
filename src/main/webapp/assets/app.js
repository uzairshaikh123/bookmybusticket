// Seat map UI: toggles .sel on buttons and mirrors comma-separated seat numbers into hidden/read-only input for POST.
function pickSeat(btn, no){
  btn.classList.toggle('sel');
  const arr=[...document.querySelectorAll('.seat.sel')].map(x=>x.textContent.trim());
  const box=document.getElementById('seats');
  if(box) box.value=arr.join(',');
}

/*
 * Client-side seat selection only; BookingServlet re-validates taken seats and amounts server-side.
 * Syncs hidden "seats" field for form POST; script is loaded deferred from header.jsp after DOM ready.
 */