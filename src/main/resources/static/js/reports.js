$(document).ready(
    function () {
        const table = $('#reports').DataTable({
            "ajax": 'ajax/reports'
        });
        $('#reports tbody').on('click', 'tr', function () {
            const data = table.row( this ).data();
            window.location.assign("details?tool=" + data[0] + "&reference=" + data[2]);
        } );
    }
);

