$(document).ready(function () {
    const tool = $('#tool').text();
    const reference = $('#reference').text();

    // Speichert Originaldaten, um bei Klick-Events auf ungekürzte Werte (z.B. Dateipfade) zuzugreifen
    const originalDataMap = {};

    // ==========================================
    // 1. INITIAL LOAD (Standardmäßig Bar-Charts)
    // ==========================================

    function initChart(target, propertyName, data) {
        originalDataMap[target] = data;
        const chartDom = $('#' + target + '-chart')[0];
        const chart = echarts.init(chartDom);

        chart.setOption(getBarOption(target, data));

        // Klick-Event für Navigation zur Issues-Tabelle
        chart.off('click');
        chart.on('click', function (params) {
            let clickValue = params.name;

            // Sonderbehandlung für fileName: Der volle Pfad wird für die URL benötigt
            if (target === 'fileName') {
                if (params.componentSubType === 'pie') {
                    clickValue = params.data.fullPath;
                } else {
                    clickValue = originalDataMap[target].labels[params.dataIndex];
                }
            }

            window.location.href = `/issues?tool=${tool}&reference=${reference}&property=${propertyName}&value=${encodeURIComponent(clickValue)}`;
        });

        chart.resize();
    }

    $.get("ajax/categories", {tool: tool, reference: reference}, function (categories) {
        initChart('categories', 'category', categories);
    });

    $.get("ajax/severity", {tool: tool, reference: reference}, function (severities) {
        initChart('severity', 'severity', severities);
    });

    $.get("ajax/fileName", {tool: tool, reference: reference}, function (fileNames) {
        initChart('fileName', 'file', fileNames);
    });

    $.get("ajax/type", {tool: tool, reference: reference}, function (types) {
        initChart('type', 'type', types);
    });

    // ==========================================
    // 2. CHART TOGGLE LOGIC (Bar / Pie)
    // ==========================================

    $('.chart-toggle').on('click', function () {
        const $btn = $(this);
        const target = $btn.data('target');
        const chartType = $btn.data('type');

        $btn.siblings().removeClass('active btn-primary').addClass('btn-outline-primary');
        $btn.removeClass('btn-outline-primary').addClass('active btn-primary');

        const url = chartType === 'pie' ? "ajax/pie/" + target : "ajax/" + target;

        $.get(url, {tool: tool, reference: reference}, function (response) {
            originalDataMap[target] = response;

            const chartDom = $('#' + target + '-chart')[0];
            const chart = echarts.getInstanceByDom(chartDom);

            let option = {};
            if (chartType === 'bar') {
                option = getBarOption(target, response);
            } else if (chartType === 'pie') {
                option = getPieOption(target, response);
            }

            chart.setOption(option, true);
        });
    });

    // ==========================================
    // 3. DROPDOWN LOGIC (Alle / Einzelansicht)
    // ==========================================

    $('#chartSelector').on('change', function () {
        const selectedValue = $(this).val();
        const $containers = $('.chart-container');

        if (selectedValue === 'all') {
            $containers.show().css('display', '');
            $containers.removeClass('col-md-12').addClass('col-md-6');
        } else {
            $containers.hide();
            const $selected = $('#' + selectedValue);
            $selected.removeClass('col-md-6').addClass('col-md-12').show();
        }

        setTimeout(function () {
            $('.overview-chart').each(function () {
                const chartInstance = echarts.getInstanceByDom(this);
                if (chartInstance) {
                    chartInstance.resize();
                }
            });
        }, 100);
    });

    // ==========================================
    // HILFSFUNKTIONEN FÜR CHART-OPTIONEN
    // ==========================================

    function getBarOption(target, data) {
        let labels = data.labels;

        if (target === 'fileName') {
            labels = data.labels.map(label => label.split(/[\\/]/).pop());
        }

        let option = {
            tooltip: {
                trigger: 'axis',
                axisPointer: {type: 'shadow'}
            },
            xAxis: {
                type: 'category',
                data: labels,
                axisLabel: {fontSize: 10}
            },
            yAxis: {type: 'value'},
            series: [{
                type: 'bar',
                data: data.values,
                itemStyle: {color: '#5470c6'}
            }]
        };

        if (target === 'fileName') {
            option.tooltip.formatter = function (params) {
                let fullPath = data.labels[params[0].dataIndex];
                return `<b>Pfad:</b> ${fullPath}<br/><b>Issues:</b> ${params[0].value}`;
            };
            option.grid = {top: 20, left: 20, right: 20, bottom: 40, containLabel: true};
            option.xAxis.axisLabel.rotate = 45;
            option.xAxis.axisLabel.interval = 'auto';
            option.dataZoom = [
                {type: 'slider', show: true, bottom: 10, height: 20, start: 0, end: 35, showDetail: false},
                {type: 'inside'}
            ];
        } else if (target === 'type') {
            option.tooltip.formatter = function (params) {
                let typeName = data.labels[params[0].dataIndex];
                return `<b>Type:</b> ${typeName}<br/><b>Issues:</b> ${params[0].value}`;
            };
            option.grid = {top: 20, left: 20, right: 20, bottom: 40, containLabel: true};
            option.xAxis.axisLabel.rotate = 45;
            option.xAxis.axisLabel.interval = 0;
            option.dataZoom = [
                {type: 'slider', show: true, bottom: 10, height: 20, start: 0, end: 50, showDetail: false},
                {type: 'inside'}
            ];
        }

        return option;
    }

    function getPieOption(target, data) {
        let pieData = data.data;

        if (target === 'fileName') {
            pieData = data.data.map(item => ({
                name: item.name.split(/[\\/]/).pop(),
                value: item.value,
                fullPath: item.name
            }));
        }

        let option = {
            tooltip: {
                trigger: 'item'
            },
            xAxis: {show: false},
            yAxis: {show: false},
            dataZoom: [],
            series: [{
                type: 'pie',
                radius: '75%',
                center: ['50%', '60%'],
                data: pieData,
                avoidLabelOverlap: true,
                label: {
                    show: true,
                    position: 'outer',
                    alignTo: 'edge',
                    margin: 20,
                    fontSize: 10,
                    formatter: '{b}: {c}'
                },
                labelLine: {
                    show: true,
                    length: 15,
                    length2: 10,
                    smooth: true
                },
                labelLayout: function (params) {
                    return { hideOverlap: true };
                },
                emphasis: {
                    itemStyle: {
                        shadowBlur: 10,
                        shadowOffsetX: 0,
                        shadowColor: 'rgba(0, 0, 0, 0.5)'
                    },
                    label: {
                        show: true,
                        fontSize: 12,
                        fontWeight: 'bold'
                    }
                }
            }]
        };

        if (target === 'fileName') {
            option.tooltip.formatter = function (params) {
                return `<b>Pfad:</b> ${params.data.fullPath}<br/><b>Issues:</b> ${params.value} (${params.percent}%)`;
            };
        }

        return option;
    }
});
