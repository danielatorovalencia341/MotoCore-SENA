<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="es"><head><meta charset="UTF-8"><title>MotoCore</title></head><body>
<h1>MotoCore | Motocicletas</h1>
<h2>Registrar motocicleta</h2>
<form method="post"><input type="hidden" name="action" value="create"><label>Marca <input name="brand" required maxlength="80"></label><label>Modelo <input name="model" required maxlength="80"></label><label>Placa <input name="plate" required maxlength="12"></label><button>Registrar</button></form>
<h2>Motocicletas registradas</h2>
<c:forEach var="m" items="${motorcycles}">
<section><form method="post"><input type="hidden" name="action" value="update"><input type="hidden" name="id" value="${m.id}"><label>Marca <input name="brand" required maxlength="80" value="<c:out value="${m.brand}"/>"></label><label>Modelo <input name="model" required maxlength="80" value="<c:out value="${m.model}"/>"></label><label>Placa <input name="plate" required maxlength="12" value="<c:out value="${m.plate}"/>"></label><button>Actualizar</button></form><form method="post"><input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${m.id}"><button>Eliminar</button></form></section>
</c:forEach></body></html>