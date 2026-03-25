$(document).ready(
    function () {
        const table = $('#info').DataTable({
            "ajax": 'ajax/info'
        });
        const error = $('#error').DataTable({
            "ajax": 'ajax/error'
        });
    }
);

