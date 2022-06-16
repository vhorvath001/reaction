
function addRowToIdentifiers(path_to_identifier, identifiers, shouldESTNameBeDisplayed) {
    var table = document.getElementById("table_identifiers");
    var row = table.insertRow(numRows);
    row.className = 'class="{% cycle \'data_table_event_odd\' \'data_table_even_line\' %}"';
    row.id = "table_identifiers_row_" + numRows;
    // label - name
    let l = document.createElement('label');
    l.innerText = path_to_identifier['name'];
    let newCell = row.insertCell(0);
    newCell.appendChild(l);
    let s = document.createElement('span');
    s.setAttribute('class', 'glyphicon glyphicon-question-sign');
    s.setAttribute('title', path_to_identifier['desc']);
    s.setAttribute('style', 'padding-left: 10px;');
    newCell.appendChild(s);
    // label - source
    let l2 = document.createElement('label');
    l2.innerText = path_to_identifier['source'];
    newCell = row.insertCell(1);
    newCell.appendChild(l2);
    // textfield
    let i = document.createElement('input');
    i.type= 'text';
    i.id = 'identifiers_value_' + numRows;
    i.name = 'identifiers_value_' + numRows;
    let identifierName = path_to_identifier['name'] + '-' + path_to_identifier['source'];
    i.value = identifiers==null || identifiers[identifierName]==null ? '' : identifiers[identifierName] ;
    i.setAttribute('class', 'form-control');
    i.required = true;
    newCell = row.insertCell(2);
    newCell.appendChild(i);
    // event source type name
    if (shouldESTNameBeDisplayed) {
        let l = document.createElement('label');
        l.innerText = path_to_identifier['event_source_type_name'];
        row.insertCell(3).appendChild(l);
    }
    // hidden parameter
    let h = document.createElement('input');
    h.type = 'hidden';
    h.id = 'identifiers_name_' + numRows;
    h.name = 'identifiers_name_' + numRows;
    h.value = identifierName;
    newCell.appendChild(h);
    numRows++;
}

function convertIdentifiersToJSON(form) {
    let formData = new FormData(form);
    let ids = {};
    for(let i=1; i <= numRows; i++) {
        if (formData.has('identifiers_name_'+i)) {
            let key = formData.get('identifiers_name_'+i);
            let val = formData.get('identifiers_value_'+i);
            ids[key] = val;
        }
    }
    if (Object.keys(ids).length != 0) {
        $('<input>').attr('type', 'hidden').attr('name', 'identifiers').attr('value', JSON.stringify(ids)).appendTo(form);
    }
    return true;
}
