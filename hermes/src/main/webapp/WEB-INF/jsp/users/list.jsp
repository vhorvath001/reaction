<%@ page session="false"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<!DOCTYPE html>
<html lang="en">

<link rel="stylesheet" type="text/css" href="<c:url value='/resources/bootstrap-3.3.7-dist/css/bootstrap.min.css'/>"/>

 	<nav class="navbar navbar-default">
		<div class="container-fluid">
<div class="navbar-header">
      <a class="navbar-brand" href="#">Hermes CRM</a>
    </div>
    <ul class="nav navbar-nav">
      <li class="active"><a href="#">Administration</a></li>
      <li><a href="#">Reports</a></li>
      <li><a href="#">Calculation</a></li>
      <li><a href="#">Statistics</a></li>
    </ul>  		
    </div>
	</nav>

<div class="container" style="padding-top:80px; padding-bottom: 120px;">
<i>Ok, so the answer to the Ultimate Question of Life, the Universe, and Everything is 42 but what is the question?</i> <br/>

	<spring:url value="/users" var="userActionUrl" />

	<form:form method="post" modelAttribute="userForm" action="${userActionUrl}">

		<button type="submit" class="btn btn-info">Let's find out!</button>
                             
	</form:form>

</div>

</body>
</html>