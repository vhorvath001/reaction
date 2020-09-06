var numRows = 1;


function addRowToIdentifiers() {
    var table = document.getElementById("table_identifiers");
    var row = table.insertRow(numRows);
    row.className = 'class="{% cycle \'data_table_event_odd\' \'data_table_even_line\' %}"';
    row.id = "table_identifiers_row_" + numRows;
    row.insertCell(0).innerHTML = '<input type="text" id="identifiers_name_'+numRows+'" name="identifiers_name_'+numRows+'" value="" class="form-control" required>';
    row.insertCell(1).innerHTML = '<input type="text" id="identifiers_desc_'+numRows+'" name="identifiers_desc_'+numRows+'" value="" class="form-control">';
    row.insertCell(2).innerHTML = '<input type="text" id="identifiers_path_'+numRows+'" name="identifiers_path_'+numRows+'" value="" class="form-control" required>';
    row.insertCell(3).innerHTML = '<button type="button" class="btn btn-secondary" ' + (numRows != 1 ? '' : 'style="visibility: hidden;"') + 'onclick="deleteRowFromIdentifiers(table_identifiers_row_' + numRows+')">Delete</button>';
    numRows++;
}


function deleteRowFromIdentifiers(rowId) {
    $(rowId).remove();
}


function loadIdentifierTable(json) {
    if (json) {
        for (identifier of json) {
            addRowToIdentifiers();
            setIdentifierField("name");
            setIdentifierField("desc");
            setIdentifierField("path");
        }
    } else {
        addRowToIdentifiers();
    }
}

function setIdentifierField(field) {
    if (identifier[field] != null) {
        $("#identifiers_"+field+"_" + (numRows-1)).val(identifier[field]);
    }
}

function buildPathToIdentifiers() {
    let form = document.forms.form_identifiers;
    let formData = new FormData(form);
    let ids = [];
    let names = new Set();
    for(let i=1; i <= numRows; i++) {
        if (formData.has('identifiers_name_'+i)) {
            let identifierName = formData.get('identifiers_name_'+i);
            if (names.has(identifierName)) {
                $("#l_identifiers_errors").text("The name must be unique!");
                return false;
            } else {
                ids.push({
                    name: identifierName,
                    desc: formData.get('identifiers_desc_'+i),
                    path: formData.get('identifiers_path_'+i)
                });
                names.add(identifierName);
            }
        }
    }
    $('<input>').attr('type', 'hidden').attr('name', 'path_to_identifiers').attr('value', JSON.stringify(ids)).appendTo('#form_identifiers');
    return true;
}