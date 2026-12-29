package com.github.dingdaoyi.controller.iot;

import com.github.dingdaoyi.config.satoken.DemoAccess;
import com.github.dingdaoyi.demo.DemoTelemetryConstants;
import com.github.dingdaoyi.entity.Device;
import com.github.dingdaoyi.core.base.BaseResult;
import com.github.dingdaoyi.core.base.PageResult;
import com.github.dingdaoyi.core.enums.ResultCode;
import com.github.dingdaoyi.model.query.DeviceAddQuery;
import com.github.dingdaoyi.model.query.DevicePageQuery;
import com.github.dingdaoyi.model.query.DeviceUpdateQuery;
import com.github.dingdaoyi.model.vo.DevicePageVo;
import com.github.dingdaoyi.model.vo.DeviceVo;
import com.github.dingdaoyi.service.DeviceService;
import com.github.dingdaoyi.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * @author dingyunwei
 */
@AllArgsConstructor
@RestController
@RequestMapping("/device")
@Tag(name = "设备管理")
public class DeviceController {
    private final ProductService productService;
    private final DeviceService deviceService;

    @GetMapping("{id}")
    @Operation(summary = "设备详情")
    public BaseResult<DeviceVo> details(@PathVariable Integer id) {
        Optional<DeviceVo> optional = deviceService.details(id);
        if (DemoAccess.isWorkflowVisitor()) {
            optional.ifPresent(device -> {
                device.setDeviceSecret(null);
                if (device.getProduct() != null) device.getProduct().setProductKey(null);
                device.setTslModel(null);
            });
        }
        return optional.map(BaseResult::success).orElse(BaseResult.fail(ResultCode.NOT_FOUND.getCode(), "设备不存在"));
    }

    @PostMapping
    @Operation(summary = "添加设备")
    public BaseResult<Boolean> save(@RequestBody @Valid DeviceAddQuery query) {
        if (!productService.existsById(query.getProductId())) {
            return BaseResult.fail(ResultCode.BAD_REQUEST.getCode(), "产品不存在");
        }
        if (DemoAccess.isWorkflowVisitor() && !DemoAccess.isTrialKey(query.getDeviceKey())) {
            return BaseResult.fail("演示设备编号须以 trial- 开头");
        }
        return BaseResult.success(deviceService.save(query.toEntity()));
    }


    @PutMapping
    @Operation(summary = "修改设备")
    public BaseResult<Boolean> update(@RequestBody @Valid DeviceUpdateQuery query) {
        if (DemoAccess.isWorkflowVisitor() && !DemoAccess.isTrialKey(deviceService.getDeviceKey(query.getId()))) {
            return BaseResult.fail("预置设备不可编辑");
        }
        return BaseResult.success(deviceService.updateById(query.toEntity()));
    }

    @DeleteMapping("{id}")
    @Operation(summary = "修改设备")
    public BaseResult<Boolean> delete(@PathVariable Integer id) {
        return BaseResult.success(deviceService.removeById(id));
    }


    @PostMapping("page")
    @Operation(summary = "设备分页列表")
    public PageResult<DevicePageVo> page(@RequestBody @Valid DevicePageQuery query) {
        boolean visitor = DemoAccess.restrictPage(query);
        if (DemoAccess.isCurrentVisitor()) {
            query.setPublicDemoDeviceKey(DemoTelemetryConstants.DEVICE_KEY);
        }
        var page = deviceService.pageByQuery(query);
        if (visitor) {
            page.getData().forEach(device -> device.setDeviceSecret(null));
        }
        return page;
    }
    @GetMapping("list")
    @Operation(summary = "设备编号搜索")
    public BaseResult<List<Device>> list(@RequestParam(required = false) Integer productId,
                             @RequestParam(required = false) Integer productTypeId,
                             @RequestParam(value = "deviceKey",required = false)String deviceKey) {
        return BaseResult.success(deviceService.list(productTypeId,productId,deviceKey));
    }

    @GetMapping("export")
    @Operation(summary = "导出设备列表Excel")
    public void export(jakarta.servlet.http.HttpServletResponse response,
                      @RequestParam(required = false) Integer productId,
                      @RequestParam(required = false) Integer productTypeId) {
        List<Device> devices = deviceService.list(productTypeId, productId, null);
        cn.hutool.poi.excel.ExcelWriter writer = cn.hutool.poi.excel.ExcelUtil.getWriter(true);
        writer.addHeaderAlias("id", "ID");
        writer.addHeaderAlias("deviceName", "设备名称");
        writer.addHeaderAlias("deviceKey", "设备Key");
        writer.addHeaderAlias("productId", "产品ID");
        writer.addHeaderAlias("createTime", "创建时间");
        writer.write(devices, true);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=devices.xlsx");
        try (java.io.OutputStream out = response.getOutputStream()) {
            writer.flush(out, true);
        } catch (java.io.IOException e) {
            throw new com.github.dingdaoyi.core.exception.BusinessException(ResultCode.BAD_REQUEST, "导出失败");
        }
    }

    @GetMapping("{id}/children")
    @Operation(summary = "获取子设备列表(网关拓扑)")
    public BaseResult<List<Device>> children(@PathVariable Integer id) {
        var devices = deviceService.lambdaQuery().eq(Device::getParentId, id).list();
        if (DemoAccess.isWorkflowVisitor()) devices.forEach(device -> device.setDeviceSecret(null));
        return BaseResult.success(devices);
    }
}
