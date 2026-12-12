@import com.katkar.devconf.security.CurrentRequest
!{var csrf = CurrentRequest.csrf();}
@if(csrf != null)
    <input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}">
@endif
