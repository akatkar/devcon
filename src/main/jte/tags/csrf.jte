@import com.katkar.devcon.security.CurrentRequest
!{var csrf = CurrentRequest.csrf();}
@if(csrf != null)
    <input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}">
@endif
