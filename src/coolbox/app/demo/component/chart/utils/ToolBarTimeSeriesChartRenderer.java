package coolbox.app.demo.component.chart.utils;

import coolbox.app.demo.component.chart.renderer.ChartDeviationStepRenderer;
import coolbox.app.demo.component.chart.renderer.ChartXYLineRenderer;
import coolbox.app.demo.component.chart.renderer.ChartStackedXYBarRenderer;
import coolbox.app.demo.component.chart.renderer.ChartXYBarRenderer;
import coolbox.app.demo.component.chart.renderer.ChartXYCurveRenderer;
import coolbox.app.demo.component.chart.renderer.ChartXYDifferenceRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import coolbox.app.demo.component.ToolBarSelection;
import coolbox.app.demo.component.chart.TimeSeriesChart;

public class ToolBarTimeSeriesChartRenderer extends ToolBarSelection<XYItemRenderer> {

    public ToolBarTimeSeriesChartRenderer(TimeSeriesChart chart) {
        super(getRenderers(), renderer -> {
            chart.setRenderer(renderer);
        });
    }

    private static XYItemRenderer[] getRenderers() {
        XYItemRenderer[] renderers = new XYItemRenderer[]{
                new ChartXYCurveRenderer(),
                new ChartXYLineRenderer(),
                new ChartXYBarRenderer(),
                new ChartStackedXYBarRenderer(),
                new ChartDeviationStepRenderer(),
                new ChartXYDifferenceRenderer()
        };
        return renderers;
    }
}
